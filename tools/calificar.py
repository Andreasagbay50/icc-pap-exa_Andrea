#!/usr/bin/env python3
"""Ejecuta Gradle y pondera la lista fija de casos a partir del XML de JUnit."""

from collections import defaultdict
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path
import json
import os
import re
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RESULTADOS = ROOT / "build/test-results/test"
SALIDA = ROOT / "build/evaluacion"
PAQUETE = "edu.ups.pap.exa."


def cargar_rubrica():
    rubrica = json.loads((ROOT / "tools/rubrica.json").read_text(encoding="utf-8"),
                         parse_float=Decimal)
    escala = Decimal(rubrica["escala"])
    grupos = rubrica["grupos"]
    claves = [(grupo["suite"], caso) for grupo in grupos for caso in grupo["casos"]]
    if (escala <= 0 or sum(grupo["puntos"] for grupo in grupos) != escala
            or any(grupo["puntos"] <= 0 or not grupo["casos"] for grupo in grupos)
            or len(claves) != len(set(claves))):
        raise ValueError("Rúbrica inválida")
    return escala, grupos


def ejecutar_gradle():
    gradle = (["cmd.exe", "/d", "/c", "gradlew.bat"] if os.name == "nt"
              else ["sh", "./gradlew"])
    comando = gradle + ["--no-daemon", "--console=plain", "test", "-Pcalificar", "--rerun-tasks"]
    with (SALIDA / "gradle.log").open("w+", encoding="utf-8") as log:
        try:
            proceso = subprocess.run(comando, cwd=ROOT, stdout=log,
                                     stderr=subprocess.STDOUT, timeout=420)
        except (OSError, subprocess.TimeoutExpired) as error:
            log.write(f"\n{error}\n")
            return "Gradle no se pudo iniciar o agotó el tiempo disponible."
        if proceso.returncode:
            log.seek(0)
            if re.search(r"\.java:\d+:\s+error:", log.read()):
                return "El código o sus firmas no compilan. Revise gradle.log."
            return "Gradle no completó la ejecución. Revise gradle.log."
    return None


def leer_resultados():
    observaciones = defaultdict(list)
    for ruta in sorted(RESULTADOS.glob("TEST-*.xml")):
        raiz = ET.parse(ruta).getroot()
        if raiz.tag != "testsuite":
            raise ValueError(f"Formato JUnit inválido en {ruta.name}")
        for caso in raiz.iter("testcase"):
            nombre = caso.get("name", "").removesuffix("()")
            clase = caso.get("classname", "")
            if not clase.startswith(PAQUETE):
                continue
            estado = "aprobada"
            falla = caso.find("failure")
            if caso.find("skipped") is not None:
                estado = "omitida"
            elif caso.find("error") is not None:
                estado = "error"
            elif falla is not None:
                tipo = falla.get("type", "")
                estado = "fallida" if "Assertion" in tipo else "error"
            observaciones[(clase.removeprefix(PAQUETE), nombre)].append(estado)
    return observaciones


def decimal(nota):
    return f"{Decimal(nota).quantize(Decimal('0.01'), rounding=ROUND_HALF_UP):.2f}"


def calcular(grupos, observaciones):
    filas = []
    for grupo in grupos:
        casos = {}
        for caso in grupo["casos"]:
            ejecuciones = observaciones.get((grupo["suite"], caso), [])
            casos[caso] = ("ausente" if not ejecuciones else
                           "duplicada" if len(ejecuciones) > 1 else ejecuciones[0])
        aprobadas = sum(estado == "aprobada" for estado in casos.values())
        nota = Decimal(grupo["puntos"]) * aprobadas / len(casos)
        filas.append((grupo, casos, aprobadas, nota))
    return filas


def guardar(escala, filas, problema):
    commit = os.environ.get("GITHUB_SHA", "local")
    lineas = ["# Calificación icc-pap-exa", "", f"Commit `{commit}`", ""]
    if problema:
        lineas += ["**Evaluación no concluyente**", "", problema, ""]
    lineas += ["| Criterio | Aprobadas | Puntaje observado | Máximo |",
               "|---|---:|---:|---:|"]
    total = Decimal(0)
    detalle = []
    for grupo, casos, aprobadas, nota in filas:
        total += nota
        lineas.append(f"| {grupo['criterio']} | {aprobadas}/{len(casos)} | "
                      f"{decimal(nota)} | {decimal(grupo['puntos'])} |")
        detalle.append({"criterio": grupo["criterio"], "casos": casos,
                        "puntaje_observado": str(nota), "maximo": str(grupo["puntos"])})
    etiqueta = "Puntaje provisional" if problema else "Calificación automática"
    lineas += ["", f"**{etiqueta} {decimal(total)} / {decimal(escala)}**", "",
               "| Caso | Estado |", "|---|---|"]
    for _, casos, _, _ in filas:
        lineas.extend(f"| {caso} | {estado} |" for caso, estado in casos.items())
    reporte = "\n".join(lineas) + "\n"
    (SALIDA / "calificacion.md").write_text(reporte, encoding="utf-8")
    (SALIDA / "calificacion.json").write_text(json.dumps({
        "commit": commit, "estado": problema or "completa", "escala": str(escala),
        "nota": None if problema else str(total), "puntaje_observado": str(total),
        "grupos": detalle,
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(reporte)


def main():
    for ruta in (SALIDA, RESULTADOS):
        if ruta.is_symlink():
            ruta.unlink()
        elif ruta.exists():
            shutil.rmtree(ruta)
    SALIDA.mkdir(parents=True)
    escala, grupos = cargar_rubrica()
    problema = ejecutar_gradle()
    try:
        observaciones = leer_resultados()
    except (ET.ParseError, OSError, ValueError) as error:
        observaciones = {}
        problema = problema or f"No se pudo leer el reporte JUnit. {error}"
    filas = calcular(grupos, observaciones)
    if not problema and any(estado in {"ausente", "duplicada"}
                            for _, casos, _, _ in filas for estado in casos.values()):
        problema = "Faltan casos esperados o existen duplicados. El denominador se conserva."
    guardar(escala, filas, problema)
    return 2 if problema else 0


if __name__ == "__main__":
    sys.exit(main())

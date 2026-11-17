#!/usr/bin/env python3
"""
Génère docs/11_Rapport_final.pdf à partir des résultats TestNG.

Usage :
    pip install reportlab
    mvn clean test
    python tools/generate_final_report.py

Sans résultats (target/surefire-reports/testng-results.xml absent), le rapport
est produit avec la mention « campagne non exécutée ».
"""
import datetime
import glob
import os
import sys
import xml.etree.ElementTree as ET

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "11_Rapport_final.pdf")

# Anomalies relevées lors de l'exploration manuelle du site (navigateur, novembre 2026)
ANOMALIES = [
    ("ANO-01", "Moyenne", "Recherche floue sans pertinence",
     "Une requête absurde (« qwxzvjkqpzzy xkcdqq » ou « zzqxw987654 ») renvoie 1 à 24 produits sans aucun rapport "
     "au lieu d'un message « aucun produit ». Le cas TC09 vérifie ce comportement attendu et échoue tant que "
     "l'anomalie existe.", "TC09"),
    ("ANO-02", "Faible", "Lien de menu cassé",
     "Un lien du méga-menu a pour href « ttps://zoom.com.tn/954-refrigerateur » (le « h » manque) : "
     "le clic ne mène pas à la catégorie Réfrigérateur.", "Hors des 20 cas"),
    ("ANO-03", "Faible", "Accessibilité : logo sans texte alternatif",
     "Le logo principal du site (img/logo-*.jpg) a un attribut alt vide ; 8 images de la page d'accueil n'ont pas d'attribut alt.",
     "Hors des 20 cas"),
    ("OBS-04", "Information", "Pas de confirmation visuelle à l'ajout au panier",
     "Contrairement au thème PrestaShop standard, aucune fenêtre #blockcart-modal n'apparaît : seul le compteur de "
     "l'en-tête passe de 0 à 1. Les tests s'appuient donc sur ce compteur.", "TC13"),
]

RECOS = [
    "Corriger la recherche : afficher « Aucun produit trouvé » quand aucun terme ne correspond (ou durcir le seuil de la recherche floue).",
    "Corriger le lien du méga-menu « Réfrigérateur » (protocole https:// complet).",
    "Renseigner les attributs alt du logo et des images pour l'accessibilité et le référencement.",
    "Ajouter une confirmation visuelle (fenêtre ou message) lors de l'ajout au panier.",
    "Ajouter des attributs de test stables (data-testid) sur les éléments clés (recherche, panier, connexion) pour fiabiliser l'automatisation.",
    "Intégrer la suite dans une chaîne CI (exécution nocturne, mode headless) et surveiller les régressions.",
]


def read_results():
    files = glob.glob(os.path.join(ROOT, "target", "surefire-reports", "**", "testng-results.xml"), recursive=True)
    if not files:
        return None
    root = ET.parse(files[0]).getroot()
    rows = []
    for m in root.iter("test-method"):
        if m.get("is-config") == "true":
            continue
        name = m.get("name")
        params = [(v.text or "").strip() for v in m.findall("./params/param/value")]
        if params:
            name += " [" + ", ".join(params) + "]"
        msg = ""
        ex = m.find("exception")
        if ex is not None:
            mm = ex.find("message")
            msg = (mm.text or "").strip().splitlines()[0][:200] if mm is not None and mm.text else ex.get("class", "")
        rows.append({"name": name, "status": m.get("status"), "duration": int(m.get("duration-ms", "0")), "msg": msg})
    return rows


def main():
    rows = read_results()
    ss = getSampleStyleSheet()
    H1 = ParagraphStyle("H1", parent=ss["Heading1"], textColor=colors.HexColor("#1F4E78"))
    H2 = ParagraphStyle("H2", parent=ss["Heading2"], textColor=colors.HexColor("#1F4E78"))
    N = ParagraphStyle("N", parent=ss["BodyText"], leading=14)
    S = ParagraphStyle("S", parent=N, fontSize=8, leading=10)

    def tbl(data, widths, header=True):
        t = Table(data, colWidths=widths, repeatRows=1 if header else 0)
        st = [("GRID", (0, 0), (-1, -1), 0.4, colors.grey), ("VALIGN", (0, 0), (-1, -1), "TOP"),
              ("FONTSIZE", (0, 0), (-1, -1), 8)]
        if header:
            st += [("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#1F4E78")),
                   ("TEXTCOLOR", (0, 0), (-1, 0), colors.white)]
        t.setStyle(TableStyle(st))
        return t

    el = [Paragraph("Rapport final - Tests fonctionnels de zoom.com.tn", H1),
          Paragraph("Selenium WebDriver + TestNG + Maven | généré le " + datetime.date.today().strftime("%d/%m/%Y"), N),
          Spacer(1, 12), Paragraph("1. Synthèse de l'exécution", H2)]

    if rows is None:
        el.append(Paragraph("<b>Campagne non exécutée.</b> Aucun fichier target/surefire-reports/testng-results.xml n'a été trouvé. "
                            "Lancez <font face='Courier'>mvn clean test</font> puis "
                            "<font face='Courier'>python tools/generate_final_report.py</font> pour remplir cette section "
                            "(résultats, durées, causes d'échec).", N))
    else:
        total = len(rows)
        p = sum(r["status"] == "PASS" for r in rows)
        f = sum(r["status"] == "FAIL" for r in rows)
        s = sum(r["status"] == "SKIP" for r in rows)
        rate = (100.0 * p / total) if total else 0.0
        el.append(Paragraph(f"{total} exécutions de tests (20 cas de test, dont 3 pilotés par jeux de données) : "
                            f"<b>{p} Passed</b>, <b>{f} Failed</b>, <b>{s} Skipped</b> - taux de réussite {rate:.1f} %. "
                            f"Durée cumulée : {sum(r['duration'] for r in rows)/1000:.0f} s.", N))
        el.append(Spacer(1, 8))
        data = [["Test", "Statut", "Durée (s)", "Message"]]
        for r in rows:
            data.append([Paragraph(r["name"], S), r["status"], f"{r['duration']/1000:.1f}", Paragraph(r["msg"] or "-", S)])
        t = tbl(data, [6 * cm, 1.6 * cm, 1.7 * cm, 7.4 * cm])
        for i, r in enumerate(rows, 1):
            col = {"PASS": "#C6EFCE", "FAIL": "#FFC7CE", "SKIP": "#FFEB9C"}.get(r["status"])
            if col:
                t.setStyle(TableStyle([("BACKGROUND", (1, i), (1, i), colors.HexColor(col))]))
        el.append(t)
        el.append(Spacer(1, 6))
        el.append(Paragraph("Captures d'écran : reports/screenshots - traces d'exception : reports/errors - "
                            "rapport détaillé : reports/rapport-execution.html.", S))

    el += [Spacer(1, 12), Paragraph("2. Anomalies détectées (exploration manuelle du site)", H2)]
    data = [["Réf.", "Gravité", "Titre", "Description", "Test lié"]]
    for a in ANOMALIES:
        data.append([a[0], a[1], Paragraph(a[2], S), Paragraph(a[3], S), a[4]])
    el.append(tbl(data, [1.4 * cm, 1.6 * cm, 3.4 * cm, 8.4 * cm, 2.0 * cm]))
    el += [Spacer(1, 12), Paragraph("3. Recommandations", H2)]
    for r in RECOS:
        el.append(Paragraph("- " + r, N))
    el += [Spacer(1, 12), Paragraph("4. Conclusion", H2),
           Paragraph("La suite couvre les parcours essentiels du site (navigation, recherche, panier, compte, contact). "
                     "Les cas échouant en raison d'une anomalie du site (par exemple TC09) sont à considérer comme des "
                     "défauts détectés et non comme des défauts de script ; les autres échecs doivent être analysés "
                     "avec les captures et traces associées.", N)]

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    SimpleDocTemplate(OUT, pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=2 * cm,
                      bottomMargin=2 * cm, title="Rapport final - zoom.com.tn").build(el)
    print("Rapport généré :", OUT)


if __name__ == "__main__":
    sys.exit(main())

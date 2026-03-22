#!/usr/bin/env python3
"""Parse JaCoCo XML report and print per-class coverage summary.

Usage:
    ./gradlew testDebugUnitTest jacocoTestReport
    python3 bin/coverage.py
"""

import xml.etree.ElementTree as ET

REPORT_PATH = 'app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml'

tree = ET.parse(REPORT_PATH)
root = tree.getroot()

print(f"{'Package/Class':<55} {'Line%':>7} {'Branch%':>8}")
print("-" * 72)

for pkg in root.findall('.//package'):
    pkg_name = pkg.get('name', '').replace('/', '.').replace('com.nutritrack.app.', '')
    for cls in pkg.findall('class'):
        cls_name = cls.get('name', '').split('/')[-1]
        if '$' in cls_name:
            continue
        line = cls.find("counter[@type='LINE']")
        branch = cls.find("counter[@type='BRANCH']")
        if line is None:
            continue
        missed_l = int(line.get('missed', 0))
        covered_l = int(line.get('covered', 0))
        total_l = missed_l + covered_l
        pct_l = (covered_l / total_l * 100) if total_l else 0

        branch_str = 'N/A'
        if branch is not None:
            missed_b = int(branch.get('missed', 0))
            covered_b = int(branch.get('covered', 0))
            total_b = missed_b + covered_b
            pct_b = (covered_b / total_b * 100) if total_b else 0
            branch_str = f'{pct_b:.0f}%'

        label = f'{pkg_name}.{cls_name}'
        print(f'{label:<55} {pct_l:>6.0f}%  {branch_str:>7}')

totals = {}
for counter in root.findall('counter'):
    t = counter.get('type')
    totals[t] = (int(counter.get('covered', 0)), int(counter.get('missed', 0)))

print("\n" + "=" * 72)
for t in ['LINE', 'BRANCH', 'METHOD', 'CLASS']:
    if t in totals:
        cov, miss = totals[t]
        total = cov + miss
        pct = cov / total * 100 if total else 0
        print(f"Overall {t:<10}: {cov:>4}/{total:<4} = {pct:.1f}%")

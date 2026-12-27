#!/usr/bin/env python3
"""Builds the package for CurseForge out of this repository: python3 release/curseforge.py

mods.json has the number of the project and of the file on CurseForge for every mod. CurseForge knows no Cleanroom, so the pack
starts on Forge, and Cleanroom Relauncher goes on with the version in overrides/config/relauncher.json. As long as our own two
mods have no numbers yet, their jars go into the package itself and its name ends in -test: CurseForge would refuse it."""
import html, json, os, subprocess, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
GAME = os.path.join(ROOT, 'instance', '.minecraft')
VERSION, FORGE, MEMORY = '0.1.0', '14.23.5.2860', 6144

mods = json.load(open(os.path.join(HERE, 'mods.json')))
listed = {('eln' if jar.startswith('eln-') else jar) for jar in open(os.path.join(ROOT, 'instance', 'mods.txt')).read().split('\n') if jar.endswith('.jar')}
relauncher = {jar for jar in mods if jar.startswith('!cleanroom-relauncher')}
if listed != set(mods) - relauncher:
    raise SystemExit('mods.txt and mods.json differ: %s' % sorted(listed ^ (set(mods) - relauncher)))
missing = [jar for jar, mod in mods.items() if not mod['file']]
target = os.path.join(HERE, 'build', 'Craftville-%s%s.zip' % (VERSION, '-test' if missing else ''))
os.makedirs(os.path.dirname(target), exist_ok=True)
manifest = {
    'minecraft': {'version': '1.12.2', 'modLoaders': [{'id': 'forge-' + FORGE, 'primary': True}], 'recommendedRam': MEMORY},
    'manifestType': 'minecraftModpack', 'manifestVersion': 1, 'name': 'Craftville', 'version': VERSION, 'author': 'nishiki001',
    'files': [{'projectID': mod['project'], 'fileID': mod['file'], 'required': True} for mod in mods.values() if mod['file']],
    'overrides': 'overrides'}
with zipfile.ZipFile(target, 'w', zipfile.ZIP_DEFLATED) as out:
    out.writestr('manifest.json', json.dumps(manifest, indent=2))
    out.writestr('modlist.html', '<ul>\n%s</ul>\n' % ''.join('<li>%s</li>\n' % html.escape(mod['name']) for mod in sorted(mods.values(), key=lambda mod: mod['name'].lower())))
    # Only what is in the repository, so nothing private or left over slips in.
    for file in subprocess.run(['git', 'ls-files', '.'], cwd=GAME, capture_output=True, text=True, check=True).stdout.splitlines():
        out.write(os.path.join(GAME, file), 'overrides/' + file)
    for folder, _, files in os.walk(os.path.join(HERE, 'overrides')):
        for file in files:
            path = os.path.join(folder, file)
            out.write(path, os.path.relpath(path, HERE))
    for start in missing:
        for jar in os.listdir(os.path.join(GAME, 'mods')):
            if jar.startswith(start):
                out.write(os.path.join(GAME, 'mods', jar), 'overrides/mods/' + jar)
print(target, '%d mods from CurseForge, inside: %s' % (len(manifest['files']), missing or 'none'))

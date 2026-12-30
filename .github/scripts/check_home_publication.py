"""Reject unintended Home implementation source before public distribution."""
from pathlib import Path, PurePosixPath
import io, re, subprocess, zipfile

ROOT = 'Code/WREN C5 Home/'
APPROVED_UTILITY = ROOT + 'WREN ESP32-C5 Home Board/flash_wren.py'
SOURCE_EXTENSIONS = {'.java','.kt','.kts','.cs','.c','.cc','.cpp','.cxx','.h','.hh','.hpp','.ino','.py','.gradle','.yaml','.yml','.xml','.ini','.toml'}

def implementation_name(name):
    p = PurePosixPath(name.replace('\\','/'))
    return (any(part.lower() in {'source','sources','src','components'} for part in p.parts)
        or p.suffix.lower() in SOURCE_EXTENSIONS
        or bool(re.search(r'(?:^|[-_ ])source(?:[-_. ]|$)', p.name, re.I)))

def inspect_archive(data, label, depth=0):
    if depth > 3:
        return [label + ': nested archive exceeds inspection limit']
    issues = []
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        for entry in archive.infolist():
            if entry.is_dir():
                continue
            name = label + '!' + entry.filename
            if implementation_name(entry.filename):
                issues.append(name)
            elif entry.filename.lower().endswith('.zip'):
                issues.extend(inspect_archive(archive.read(entry), name, depth+1))
    return issues

def main():
    paths = subprocess.check_output(['git','ls-files'],text=True).splitlines()
    issues = []
    for name in paths:
        if not name.startswith(ROOT) or name == APPROVED_UTILITY:
            continue
        relative = name[len(ROOT):]
        if implementation_name(relative):
            issues.append(name)
        elif name.lower().endswith('.zip'):
            issues.extend(inspect_archive(Path(name).read_bytes(), name))
    if issues:
        raise SystemExit('BLOCKED: Home implementation source must stay private.\n' + '\n'.join(issues))
    print('PASS: Home publication contains approved binaries/end-user materials and no detected implementation sources.')

if __name__ == '__main__':
    main()

"""Fixture fictícia TF-24: alteració reversible per validar el missatge React."""
import argparse
import json
from pathlib import Path
import re
import subprocess
import uuid

ROOT = Path(__file__).resolve().parent.parent

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("phase", choices=("altera", "restaura"))
    phase = parser.parse_args().phase
    s = json.loads((ROOT / "build" / "persistencia-f4.json").read_text())
    fid, task = int(s["file"]), int(s["task"])
    marker = s["marker"]
    assert re.fullmatch(r"[0-9a-f]{12}", marker)
    assert s["name"] == "Persistencia F4 " + marker
    original = ("Document fictici de persistència " + marker + "\n").encode()
    changed = b"X" + original[1:]
    query = f"SELECT internal_name FROM files WHERE id={fid} AND task_id={task} AND original_name='persistencia.txt'"
    internal = subprocess.run(
        ["docker", "compose", "exec", "-T", "db", "psql", "-U", "postgres",
         "-d", "taskflow_app", "-At", "-v", "ON_ERROR_STOP=1", "-c", query],
        cwd=ROOT, check=True, capture_output=True, text=True).stdout.strip()
    assert str(uuid.UUID(internal)) == internal
    storage = ROOT / "storage"
    path = storage / internal
    assert not storage.is_symlink() and not path.is_symlink() and path.is_file()
    before = path.read_bytes()
    expected, replacement = (original, changed) if phase == "altera" else (changed, original)
    assert before == expected, "Fitxer no coincideix amb la fixture; no es modifica"
    path.write_bytes(replacement)
    assert path.read_bytes() == replacement
    print(s["name"])
    print("Fixture fictícia alterada; restaura després de la prova UI" if phase == "altera"
          else "Fixture fictícia restaurada amb els bytes originals")

if __name__ == "__main__":
    main()

"""Check the packaged app identity/version against source and the accepted M7 floor."""
from pathlib import Path
import re


def verify(badging: str, source: str):
    package = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging)
    assert package, "Packaged version metadata missing"
    code = re.search(r"versionCode\s*=\s*(\d+)", source)
    name = re.search(r'versionName\s*=\s*"([^"]+)"', source)
    assert code and name, "Source version missing"
    assert package[1] == "com.mobiusmuse.innerorbit", "Unexpected package ID"
    assert package[2] == code[1] and package[3] == name[1], "Packaged/source version mismatch"
    assert int(package[2]) > 22, "Must be a sequential update above accepted M7 versionCode 22"
    assert package[3].startswith("0.8.0-m8"), "Expected M8 versionName"
    return f"versionCode={package[2]}; versionName={package[3]}; M7 floor=22"


if __name__ == "__main__":
    result = verify(Path("build/distribution/apk-badging.txt").read_text(), Path("app/build.gradle.kts").read_text())
    print(f"::notice title=Packaged update version::{result}")

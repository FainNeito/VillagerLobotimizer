"""Build the independent Leaf companion. Pass a javac @file with the server classpath."""
from pathlib import Path
import os
import subprocess
import sys
import tempfile
import zipfile

root = Path(__file__).resolve().parent
classpath, work, output = map(Path, sys.argv[1:])
with tempfile.TemporaryDirectory(dir=work) as temp:
    classes = Path(temp)
    def compile_sources(folder):
        subprocess.run(["javac", "@" + str(classpath), "-proc:none", "-d", temp,
                        *map(str, sorted((root / folder).glob("*.java")))], check=True)

    compile_sources("src")
    with zipfile.ZipFile(classes / "plugin.jar", "w") as jar:
        for name, path in [("META-INF/MANIFEST.MF", root / "MANIFEST.MF"),
                           ("plugin.yml", root / "plugin.yml")]:
            jar.writestr(zipfile.ZipInfo(name), path.read_text().encode() + (b"\n" if name.endswith(".MF") else b""))
        for path in sorted(classes.rglob("*.class")):
            jar.writestr(zipfile.ZipInfo(path.relative_to(classes).as_posix()), path.read_bytes())
    # Keep test code out of the plugin. Put the packaged classes first for both steps.
    argfile = classes / "test.args"
    cp = classpath.read_text().strip()
    if not cp.startswith('-classpath "'):
        raise ValueError('Expected -classpath "..."')

    argfile.write_text(cp.replace('-classpath "', '-classpath "' + (classes / "plugin.jar").as_posix()
                                  + os.pathsep + classes.as_posix() + os.pathsep, 1))
    classpath = argfile
    compile_sources("test")
    subprocess.run(["java", "@" + str(argfile), "net.enthusia.hero.SchedulerTest"], check=True)
    output.write_bytes((classes / "plugin.jar").read_bytes())

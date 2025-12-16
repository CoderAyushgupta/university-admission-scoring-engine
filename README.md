# AdmissionsEngine — quick run & decompile

This workspace contains a small Java admissions processor.

Quick run (PowerShell/Command Prompt):

```powershell
javac *.java
java AdmissionsEngine
```

If you only have `.class` files and want to see readable source, I decompiled the `.class` files into `decompiled/` using CFR decompiler:

```powershell
java -jar tools\cfr.jar *.class --outputdir decompiled
```

Files added:
- `tools/cfr.jar` — CFR Java decompiler
- `decompiled/` — recovered `.java` sources
- `run.bat` — one-line compile & run helper

If you want, I can:
- Add the decompiled `.java` files into the workspace root (replace or alongside current sources)
- Add a `decompile.bat` to automate decompilation
- Permanently add JDK to system PATH so `java` works in new shells

Tell me which of the above you'd like next.
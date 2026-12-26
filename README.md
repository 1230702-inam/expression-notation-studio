# Expression Notation Studio

A JavaFX application for validating, converting and evaluating expressions in different notations.

## Features

Expression conversion, syntax validation, custom operator precedence, and report generation.

## Technologies

Java, JavaFX, CSS.

## Build and run

Install a JDK and the JavaFX SDK. Set `PATH_TO_FX` to the SDK’s `lib` directory. From the repository root, use PowerShell.

```powershell
New-Item -ItemType Directory -Force build | Out-Null
$files = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac --module-path $env:PATH_TO_FX -d build $files
Copy-Item src/application/application.css build/application/
java --module-path "$env:PATH_TO_FX;build" -m project333/application.Main
```

## Project status

Review draft. Verify sharing permissions and run the application before publishing. Original source credits are retained.

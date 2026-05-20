@echo off
REM run_extractors.bat - compile & run StaticRelationsExtractor + DynamicRelationsExtractor on Windows
REM Usage:
REM   run_extractors.bat <pattern_folder_name> [ALL|<example_csv_name_without_ext>]
REM Examples:
REM   run_extractors.bat abstractfactorypatterns ALL
REM   run_extractors.bat abstractfactorypatterns AbstractFactory_03

setlocal enabledelayedexpansion

REM ----- Configuration (change if your layout differs) -----
set ROOT=%~dp0
REM Remove trailing backslash if present
if "%ROOT:~-1%"=="\" set ROOT=%ROOT:~0,-1%

set SRC=%ROOT%\src
set OUT=%ROOT%\output
set DATA=%ROOT%\data
set LIB=%ROOT%\lib
set BUILD=%ROOT%\build

REM ----- Args -----
if "%1"=="" (
  echo Usage: %~nx0 ^<pattern_folder_name^> [ALL^|<example_name_without_ext^>]
  goto :eof
)
set PATTERN=%1
set EXAMPLE=%2

if "%EXAMPLE%"=="" set EXAMPLE=ALL

echo ROOT   = %ROOT%
echo SRC    = %SRC%
echo DATA   = %DATA%
echo OUT    = %OUT%
echo LIB    = %LIB%
echo PATTERN= %PATTERN%
echo EXAMPLE= %EXAMPLE%

REM ----- Create build dir -----
if not exist "%BUILD%" mkdir "%BUILD%"

REM ----- Build CLASSPATH (include jars in lib if present) -----
set CLASSPATH=%BUILD%;
if exist "%LIB%\*.jar" (
  for %%j in ("%LIB%\*.jar") do (
    set CLASSPATH=!CLASSPATH!;%%~fj
  )
)

REM ----- Compile all java sources under src\ -----
echo Compiling Java sources...
del /q "%BUILD%\sources.txt" 2>nul
(for /r "%SRC%" %%f in (*.java) do @echo %%f) > "%BUILD%\sources.txt"

if not exist "%BUILD%\sources.txt" (
  echo No Java sources found in %SRC%
  goto :eof
)

javac -cp "%CLASSPATH%" -d "%BUILD%" @"%BUILD%\sources.txt"
if ERRORLEVEL 1 (
  echo javac failed. Make sure JavaParser jars are in %LIB% (if used) and check compile errors.
  goto :eof
)

echo Compilation done.

REM ----- Run StaticRelationsExtractor once for the pattern -----
echo Running StaticRelationsExtractor for pattern: %PATTERN%
REM java classpath uses ; on Windows
java -cp "%CLASSPATH%" StaticRelationsExtractor %PATTERN% %SRC% %OUT%
if ERRORLEVEL 1 (
  echo StaticRelationsExtractor failed.
  goto :eof
)

REM ----- Determine trace folder name variants -----
REM Many of your data folders are capitalized (e.g., AbstractFactory). Try both.
set DATA_CAND1=%DATA%\%PATTERN%
set DATA_CAND2=%DATA%\%PATTERN:~0,-8%
REM attempt to capitalize first letter of base if pattern ends with 'patterns'
REM (simple heuristic)
set FOUND_TRACE_FOLDER=
if exist "%DATA_CAND1%" (
  set FOUND_TRACE_FOLDER=%DATA_CAND1%
) else (
  if exist "%DATA_CAND2%" (
    set FOUND_TRACE_FOLDER=%DATA_CAND2%
  ) else (
    REM try capitalized base name (AbstractFactory)
    set BASE=%PATTERN:~0,-8%
    if not "%BASE%"=="" (
      set /a dummy=0
      set BASECAP=%BASE:~0,1%
      for /f "tokens=1" %%A in ('cmd /u /c echo %BASECAP%') do set BASECAP=%%A
      REM quick capitalize first char
      set FIRST=%BASE:~0,1%
      set REST=%BASE:~1%
      set CAPITAL=%FIRST%
      REM Uppercase first char using powershell quick (if installed)
      for /f "usebackq tokens=* delims=" %%X in (`powershell -NoProfile -Command "'%FIRST%'.ToUpper()"`) do set CAPITAL=%%X
      set MAYBE=%CAPITAL%%REST%
      if exist "%DATA%\%MAYBE%" (
        set FOUND_TRACE_FOLDER=%DATA%\%MAYBE%
      )
    )
  )
)

REM fallback: try direct data\AbstractFactory etc.
if "%FOUND_TRACE_FOLDER%"=="" (
  echo Warning: Could not automatically locate data folder for pattern. Falling back to %DATA%\%PATTERN%
  set FOUND_TRACE_FOLDER=%DATA%\%PATTERN%
)

echo Trace folder = %FOUND_TRACE_FOLDER%

REM ----- Process traces -----
if /I "%EXAMPLE%"=="ALL" (
  echo Processing all CSVs under %FOUND_TRACE_FOLDER% ...
  if not exist "%FOUND_TRACE_FOLDER%" (
    echo Trace folder not found: %FOUND_TRACE_FOLDER%
    goto :eof
  )
  for %%T in ("%FOUND_TRACE_FOLDER%\*.csv") do (
    echo -----------------------------
    echo Processing trace: %%~nT
    java -cp "%CLASSPATH%" DynamicRelationsExtractor %PATTERN% "%%~fT" %DATA% %OUT%
    if ERRORLEVEL 1 (
      echo DynamicRelationsExtractor failed for %%~nT
      goto :eof
    )
  )
) else (
  REM single example name given; look for csv file
  set EXNAME=%EXAMPLE%
  if not exist "%FOUND_TRACE_FOLDER%\%EXNAME%.csv" (
    if not exist "%FOUND_TRACE_FOLDER%\%EXNAME%" (
      echo Example file not found: %FOUND_TRACE_FOLDER%\%EXNAME%.csv
      goto :eof
    ) else (
      set TRACEFILE=%FOUND_TRACE_FOLDER%\%EXNAME%
    )
  ) else (
    set TRACEFILE=%FOUND_TRACE_FOLDER%\%EXNAME%.csv
  )
  echo Processing single trace: %TRACEFILE%
  java -cp "%CLASSPATH%" DynamicRelationsExtractor %PATTERN% "%TRACEFILE%" %DATA% %OUT%
  if ERRORLEVEL 1 (
    echo DynamicRelationsExtractor failed.
    goto :eof
  )
)

echo All done. Check output\%PATTERN%\* for relations.json files.
endlocal

@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0" || exit /b 1

set "JAR=build\libs\JavaOs-1.0.jar"
if exist "JavaOs-1.0.jar" set "JAR=JavaOs-1.0.jar"
if not exist "%JAR%" (
    if not exist "gradlew.bat" (
        echo Поместите JavaOs-1.0.jar рядом с JavaOs.bat или скачайте проект целиком.
        goto error
    )
    echo Первая сборка JavaOS...
    call gradlew.bat -q jar <nul
    if errorlevel 1 goto error
)

java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar "%JAR%"
if errorlevel 1 goto error
popd
exit /b 0

:error
echo Не удалось запустить JavaOS. Проверьте, что установлен JDK 21 и команда java доступна в PATH.
popd
pause
exit /b 1

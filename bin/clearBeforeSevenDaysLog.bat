@echo off
setlocal enabledelayedexpansion
set "current_directory=%cd%"
set "target_directory=%current_directory%\bolt\logs"
rem  set "target_directory=C:\liyudong\deploy\bolt\logs"
set "days_to_keep=7"

echo clean ... %target_directory% 中 %days_to_keep% days files...

for /f "usebackq" %%I in (`powershell -Command "(Get-Date).AddDays(-%days_to_keep%).ToString('yyyy-MM-dd')"`) do set "seven_days_ago=%%I"

echo %seven_days_ago%
REM 清理7天前的文件
for /R "%target_directory%" %%F in (*) do (
set "filename=%%~nxF"
    set "date_string=!filename:~-14,10!"

    echo File: %%F
echo date_string !date_string!
set "fact_date=!date_string:~0,4!"
set "fact_date_m=!date_string:~5,2!"
set "fact_date_d=!date_string:~8,2!"
set "finaDate=!fact_date!-!fact_date_m!-!fact_date_d!
set "fType=!filename:~-3!"
set "extension=!filename:~-3!"
call :compare_dates !seven_days_ago! !finaDate!
echo !result!  !Ftype! !finaDate! !date_string!





if !finaDate! equ !date_string! if  "!Ftype!" equ "log" if  !result!  equ 1 (

 del %%F
)

)

echo clear finished。
:compare_dates

set "date1=%~1"
set "date2=%~2"
if "%date1%" lss "%date2%" (
    set "result=-1"
) else if "%date1%" gtr "%date2%" (
    set "result=1"
) else (
    set "result=0"
)



exit /b
endlocal



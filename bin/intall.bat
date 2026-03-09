@echo off
chcp 65001
setlocal enabledelayedexpansion
REM def a lot of var
cd /d "%~dp0"
set "current_directory=%cd%"
set "server=127.0.0.1"
set "database=广西南山风电场"
set "username=sa"
set "password=123456"
set "tempFile=%current_directory%\sqlcmd_output.txt"
set "filePath=%current_directory%\bolt\config\application-druid.yml"
set database_user_name_success=0
set database_is_exits=0
set user_table_is_exits=0
set tableCount=0

REM first get username and password from config file

call :readDataBaseUserNameAndPasswordFromConfig
:check_database_user_password
call :checkDataBaseUserNameAndPassword
call :checkDataBaseIsExits
call :checkUserTableIsExits
call :startMq
call :startApp
goto :end

:checkDataBaseUserNameAndPassword
echo check database user and password
sqlcmd -S %server% -U %username% -P %password%  -Q "SELECT SUCCESS" -o "%tempFile%"
findstr /C:"SUCCESS" "%tempFile%" >nul
IF !ERRORLEVEL!  EQU 0 (
	echo database username and password check success
	call :writeDataBaseUserNameAndPasswordToConfig
	exit /b
) else (
	 echo database username and password check is  wrong
	 echo please input database username and password

	set /p username=please input SqlSever username::
	set /p password=please input SqlSever password::
	goto :check_database_user_password
)
exit /b

:checkDataBaseIsExits
set "tempdatabaseFile=output_database.txt"
sqlcmd -S 127.0.0.1 -U %username% -P %password% -Q "SELECT name FROM sys.databases WHERE name = '%database%'" > %tempdatabaseFile%
findstr /C:1 %tempdatabaseFile% >nul
if !errorlevel! equ 0 (
   echo check database %database% exits
   exit /b
) else (
      echo create database %database%
	  call :createDatabase
)
rem del  %tempdatabaseFile%

exit /b

:checkUserTableIsExits
set checktableFile=output.txt
set query=SELECT COUNT(*) FROM sys.tables WHERE type = 'U'
sqlcmd -S %server% -d %database% -U %username% -P %password%  -Q "%query%" -h -1 -W >%checktableFile%
for /f %%A in (%checktableFile%) do (

    set "tableCount=%%A"
    goto :next
)
:next
del %checktableFile%

if !tableCount! equ 0 (
    echo database  %database% is empty ,start to import data....
    call :importTableData
    exit /b
) else (
     echo check tables is ok
    set  user_table_is_exits=1

    exit /b
)

exit /b

:createDatabase
sqlcmd -S 127.0.0.1 -U %username% -P %password% -Q "CREATE DATABASE %database% "
if !errorlevel! equ 0 (
    echo create database success
)

exit /b

:readDataBaseUserNameAndPasswordFromConfig
echo read username and password from config file
for /f "usebackq tokens=1,2 delims=: " %%a in ("%filePath%") do (
    REM 提取用户名和密码存储到变量中
    if "%%a"=="database_username" (
    set username=%%b
    )
	    if "%%a"=="database_password" (
		  set password=%%b
		 exit /b
    )

)
exit /b

:writeDataBaseUserNameAndPasswordToConfig
REM 使用临时文件存储修改后的内容

set userNameReadFlag=0
set passwordReadFlag=0
REM 逐行读取文件内容并进行替换


(for /f "usebackq delims=" %%a in ("%filePath%") do (
    REM 替换用户名
    set "line=%%a"
    set "newline=%%a"

    Rem 读取用户名
    if !userNameReadFlag!==0 (
         call :judgeStrIsIncludeSubStr "!line!" "database_username"
         set "return_value=!errorlevel!"

         if !return_value!==0 (
         set userNameReadFlag=1
         set "newline=database_username: !username!"
         )
    )
    if !passwordReadFlag!==0 (
             call :judgeStrIsIncludeSubStr "!line!" "database_password"
             set "return_value=!errorlevel!"
             if !return_value!==0 (
             set passwordReadFlag=1

                 set "newline=database_password: !password!"
             )
    )

  echo !newline!


))>%current_directory%\temp.config

REM 替换原始文件
move /y "%current_directory%\temp.config" "%filePath%"
echo modify config file finished
exit /b

:importTableData
echo impart data
sqlcmd -S 127.0.0.1 -d %database% -U %username% -P %password% -i %current_directory%\SQL\dbo.sql
if !errorlevel! equ 0 (
    echo Importing data success
   exit /b

) else (
   echo import data fail,exit app start
   pause

)
exit /b

:judgeStrIsIncludeSubStr

echo %1 | findstr /C:%2 >nul
if %errorlevel%==1 (

    exit /b 1
) else (

    exit /b 0
)
eixt /b


:startMq
start  %current_directory%\apache-activemq-5.18.3\bin\win64\activemq.bat
exit /b
:startApp
cd %cd%/bolt
chcp 65001
start bolt_start.bat
exit /b
:end
echo all success

endlocal
del  sqlcmd_output.txt
del output_database.txt
pause

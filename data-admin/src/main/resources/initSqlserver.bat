::执行初始化SQL脚本
CHCP 65001
REM 查看编码
::osql -S %dbhost% -U %dbuser% -P %dbpasswd% -d %dbName% -i %sqlpath%%sqlfile%
::sqlcmd -U sa -P 123456 -S 127.0.0.1 -d GXFDC -r -e -i "sql/SqlServer_20220220.sql"  -f 65001
::sqlcmd -U %1 -P %2 -S %3 -d %4 -r -e -i "%5"  -f 65001
sqlcmd -S %1 -d %2 -r -e -i "%3"  -f 65001
ECHO 数据库脚本初始化完成!
taskkill -f -t -im cmd.exe && exit
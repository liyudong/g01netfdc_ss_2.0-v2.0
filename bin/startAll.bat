set "current_directory=%cd%"
start  %current_directory%\apache-activemq-5.18.3\bin\win64\activemq.bat
cd %cd%/bolt
chcp 65001
start bolt_start.bat
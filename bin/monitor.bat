 @echo off
title please dont this winoow, i am viewing java 
:loop

for /f "tokens=2 delims==" %%i in ('wmic os get localdatetime /value') do set datetime=%%i
set timestamp=%datetime:~0,4%%datetime:~4,2%%datetime:~6,2%%datetime:~8,2%%datetime:~10,2%%datetime:~12,2%


set filename=memory_%timestamp%.txt




for /f "tokens=1" %%i in ('jps -l ^| find "data-admin.jar"') do set pid=%%i


jcmd %pid% GC.heap_info  1>D:\deploy\monitor\%filename%

tasklist /nh /fi "status eq running" /fo csv /v | sort /r /+61 > "D:\deploy\monitor\%filename%.mem"

tasklist /fi "status eq running" /v /fo csv | findstr /r /v "^$" > "D:\deploy\monitor\%filename%.cpu"

# 获取进程信息
$processes = Get-Process

# 创建一个新的文本文件
$outputFile = "TaskManagerInfo%timestamp%.txt"

# 打开文件以追加数据
$fileStream = [System.IO.File]::Append($outputFile)
$streamWriter = [System.IO.StreamWriter]::new($fileStream)

# 遍历每个进程并将 CPU 和内存占用信息写入文件
foreach ($process in $processes) {
    $cpuUsage = $process.CPU
    $memoryUsage = $process.WorkingSet / 1MB

    $line = "进程名称: $($process.Name)`r`n" +
            "CPU 占用: $cpuUsage%`r`n" +
            "内存占用: $memoryUsage MB`r`n" +
            "--------------------------`r`n"

    # 写入数据到文件
    $streamWriter.WriteLine($line)
}

# 关闭文件流
$streamWriter.Close()
$fileStream.Close()


timeout /t 900

goto loop
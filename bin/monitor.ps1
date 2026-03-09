$interval = 300  # 检测间隔（以秒为单位）
$threshold = 80  # 警告阈值（超过阈值将触发警报）

while ($true) {
    $cpuUsage = (Get-Counter '\Processor(_Total)\% Processor Time').CounterSamples.CookedValue
    $memUsage = (Get-Counter '\Memory\% Committed Bytes In Use').CounterSamples.CookedValue

    $timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
    $filename = "Usage_$timestamp.txt"

    $output = "CPU 使用率: $cpuUsage%`r`n"
    $output += "内存使用率: $memUsage%`r`n"

    if ($cpuUsage -ge $threshold) {
        $output += "警告：CPU 使用率超过阈值！`r`n"
    }

    if ($memUsage -ge $threshold) {
        $output += "警告：内存使用率超过阈值！`r`n"
    }

    $output | Out-File -FilePath $filename -Append

    Start-Sleep -Seconds $interval
}
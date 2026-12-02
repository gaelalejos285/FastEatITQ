$p = Get-Command python -ErrorAction SilentlyContinue
if ($p) {
    Write-Output $p.Source
} else {
    $f = Get-ChildItem -Path 'C:\Users\gaela' -Filter 'python.exe' -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($f) {
        Write-Output $f.FullName
    } else {
        Write-Output 'No python'
    }
}

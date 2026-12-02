$pdfPath = 'C:\Users\gaela\Downloads\SCD1027 - 12-11 - Proyecto Final.pdf'
$bytes = [System.IO.File]::ReadAllBytes($pdfPath)
$text = [System.Text.Encoding]::UTF8.GetString($bytes)
[System.IO.File]::WriteAllText('C:\Users\gaela\AndroidStudioProjects\FastEatITQ\pdf_raw.txt', $text)
Write-Output "Done"

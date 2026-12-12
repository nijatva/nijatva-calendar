# nijatva-calendar

Generated from the template, then filled in: a month grid, a day list, and events stored on the device.

## The decision that shaped it
The month grid is arithmetic — days in the month, which weekday the 1st falls on — and that
is where a calendar goes wrong quietly. Eight tests cover it.

## Policy
Checked against the suite policy before packaging: `--class utility`, **0 problems**.
Static checks: every `R.string` reference defined, braces balanced, manifest valid.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-calendar.zip"
if (Test-Path "$HOME\Downloads\calendar") { Remove-Item "$HOME\Downloads\calendar" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\calendar" -Force
if (-not (Test-Path "$HOME\ncal\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-calendar.git ncal }
cd $HOME\ncal; git pull --rebase 2>&1 | Out-Null
Copy-Item "$HOME\Downloads\calendar\calendar\*" "$HOME\ncal\" -Recurse -Force
git status --short
git add -A; git commit -m "calendar: a month grid"; git push
Write-Host "calendar pushed" -ForegroundColor Green
```

## Not built, and why
See the notes at the end of the app's own README. The short version: each of these is a working
first version of one screen, not a finished app.

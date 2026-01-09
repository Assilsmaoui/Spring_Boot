@echo off
setlocal enabledelayedexpansion
pushd "c:\Users\HP\Downloads\training-center (2)\training-center\frontend\front"
if "%1"=="/install" (
  echo Installing dependencies...
  npm install
)
echo Starting Angular dev server...
npm start
popd

@echo off
chcp 65001 >nul
title 미톡 (Me Talk) - 카톡 내게쓰기 어플 실행기
color 0E

echo ========================================================
echo        미톡 (Me Talk) 카톡 내게쓰기 어플리케이션
echo ========================================================
echo.
echo [1] 미톡 어플리케이션을 전체화면 앱 모드로 실행합니다...
echo.

set TARGET_PATH=%~dp0index.html

:: Microsoft Edge 앱 모드 (주소창 없는 실제 어플 창)
start msedge --app="file:///%TARGET_PATH%" --window-size=460,860 2>nul
if %errorlevel% equ 0 goto END

:: Chrome 앱 모드
start chrome --app="file:///%TARGET_PATH%" --window-size=460,860 2>nul
if %errorlevel% equ 0 goto END

:: 기본 브라우저 실행 fallback
start "" "%TARGET_PATH%"

:END
echo [2] 실행이 완료되었습니다! 
echo.
echo * 모바일(스마트폰)에 설치하려면:
echo   - 함께 생성된 [미톡_스마트폰_원클릭_설치.html] 을 카톡에 보내거나 폰에서 터치하세요!
echo.
timeout /t 3 >nul
exit

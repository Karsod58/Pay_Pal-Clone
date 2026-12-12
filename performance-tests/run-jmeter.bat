@echo off
REM Windows batch script to run JMeter performance tests

echo Starting JMeter Performance Tests for PayPal Clone...
echo.

REM Set JMETER_HOME - Update this path to your JMeter installation
set JMETER_HOME=C:\apache-jmeter

REM Create results directory if it doesn't exist
if not exist "results" mkdir results

REM Run JMeter in non-GUI mode
echo Running API Load Test...
%JMETER_HOME%\bin\jmeter.bat -n -t api-load-test.jmx -l results\api-load-test-results.jtl -e -o results\html-report

echo.
echo Performance tests completed!
echo Results saved to: results\html-report\index.html
echo.
pause

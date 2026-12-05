@echo off`nchcp 65001 > nul`njava -jar "%~dp0target\habits-cli-1.0.0-jar-with-dependencies.jar" %*

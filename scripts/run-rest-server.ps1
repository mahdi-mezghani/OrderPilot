Set-Location "$PSScriptRoot\.."
mvn -q exec:java "-Dexec.mainClass=com.orderpilot.rest.RestServer"

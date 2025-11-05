"# firstkidbankautomation"  

## Java 21 upgrade

This project has been updated to target Java 21 (latest LTS). Follow the steps below to set up your environment on Windows and build the project.

1. Install a Java 21 JDK (Eclipse Temurin / Adoptium recommended):

	- Download and install a JDK 21 distribution (for example: https://adoptium.net).

2. Set JAVA_HOME and update PATH in PowerShell (replace the path below with your JDK 21 install path):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21'
$env:PATH = "$env:JAVA_HOME\\bin;" + $env:PATH
```

3. Verify Java and Maven:

```powershell
mvn -v
java -version
```

4. Build the project:

```powershell
mvn clean package
```

If you run into compilation failures after switching to Java 21, reply here and I can help update code or dependencies as needed.

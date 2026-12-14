# Maven Installation Guide for Windows

This guide will help you install Maven on Windows to run the PayPal Clone test automation framework.

---

## Step 1: Download Maven

1. Visit the official Maven download page:
   - **URL:** https://maven.apache.org/download.cgi

2. Download the latest **Binary zip archive**:
   - Look for `apache-maven-3.9.6-bin.zip` or newer
   - Click on the `.zip` link (not the `.tar.gz`)

3. Save the file to your Downloads folder

---

## Step 2: Extract Maven

1. Navigate to your Downloads folder
2. Right-click on `apache-maven-3.9.6-bin.zip`
3. Select **Extract All...**
4. Choose extraction location: `C:\Program Files\`
5. You should now have: `C:\Program Files\apache-maven-3.9.6\`

**Alternative Location (if no admin rights):**
- Extract to: `C:\Users\Asus\apache-maven-3.9.6\`

---

## Step 3: Set Environment Variables

### Option A: Using System Properties GUI

1. **Open System Properties:**
   - Press `Win + R`
   - Type: `sysdm.cpl`
   - Press Enter

2. **Navigate to Environment Variables:**
   - Click the **Advanced** tab
   - Click **Environment Variables** button

3. **Create MAVEN_HOME:**
   - Under **System variables** (or User variables)
   - Click **New**
   - Variable name: `MAVEN_HOME`
   - Variable value: `C:\Program Files\apache-maven-3.9.6`
   - Click **OK**

4. **Update PATH:**
   - Under **System variables** (or User variables)
   - Find and select **Path**
   - Click **Edit**
   - Click **New**
   - Add: `%MAVEN_HOME%\bin`
   - Click **OK** on all windows

### Option B: Using PowerShell (Requires Admin)

```powershell
# Set MAVEN_HOME
[System.Environment]::SetEnvironmentVariable('MAVEN_HOME', 'C:\Program Files\apache-maven-3.9.6', [System.EnvironmentVariableTarget]::Machine)

# Add to PATH
$currentPath = [System.Environment]::GetEnvironmentVariable('Path', [System.EnvironmentVariableTarget]::Machine)
$newPath = $currentPath + ';%MAVEN_HOME%\bin'
[System.Environment]::SetEnvironmentVariable('Path', $newPath, [System.EnvironmentVariableTarget]::Machine)
```

---

## Step 4: Verify Installation

1. **Open a NEW PowerShell window** (important - must be new)

2. Run verification command:
   ```powershell
   mvn --version
   ```

3. Expected output:
   ```
   Apache Maven 3.9.6
   Maven home: C:\Program Files\apache-maven-3.9.6
   Java version: 17.x.x, vendor: Oracle Corporation
   Java home: C:\Program Files\Java\jdk-17
   Default locale: en_US, platform encoding: UTF-8
   OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
   ```

---

## Step 5: Verify Java Installation

Maven requires Java. Verify Java is installed:

```powershell
java -version
```

Expected output:
```
java version "17.0.x" or higher
```

**If Java is NOT installed:**
1. Download JDK 17 from: https://www.oracle.com/java/technologies/downloads/
2. Install JDK
3. Set `JAVA_HOME` environment variable
4. Add `%JAVA_HOME%\bin` to PATH

---

## Step 6: Configure Maven Settings (Optional)

Create or edit `C:\Users\Asus\.m2\settings.xml`:

```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
                              http://maven.apache.org/xsd/settings-1.0.0.xsd">
    
    <localRepository>C:/Users/Asus/.m2/repository</localRepository>
    
    <mirrors>
        <mirror>
            <id>central</id>
            <mirrorOf>central</mirrorOf>
            <name>Maven Central</name>
            <url>https://repo.maven.apache.org/maven2</url>
        </mirror>
    </mirrors>
</settings>
```

---

## Step 7: Run Your First Maven Command

Navigate to the PayPal Clone project:

```powershell
cd D:\Desktop\paypal_clone
mvn --version
mvn clean install
```

---

## Troubleshooting

### Issue 1: "mvn is not recognized"
**Solution:**
- Close ALL PowerShell/Command Prompt windows
- Open a NEW window
- If still not working, restart your computer
- Verify PATH includes `%MAVEN_HOME%\bin`

### Issue 2: "JAVA_HOME not set"
**Solution:**
```powershell
# Check Java installation
java -version

# Set JAVA_HOME (replace path with your Java installation)
[System.Environment]::SetEnvironmentVariable('JAVA_HOME', 'C:\Program Files\Java\jdk-17', [System.EnvironmentVariableTarget]::Machine)
```

### Issue 3: "Could not find or load main class"
**Solution:**
- Verify JAVA_HOME points to JDK (not JRE)
- Verify Maven bin directory is in PATH

### Issue 4: Slow downloads
**Solution:**
- Maven downloads dependencies on first run
- This is normal and can take 10-30 minutes
- Subsequent runs will be much faster

---

## Quick Reference

### Environment Variables
```
MAVEN_HOME = C:\Program Files\apache-maven-3.9.6
Path = %MAVEN_HOME%\bin (add this to existing PATH)
JAVA_HOME = C:\Program Files\Java\jdk-17 (if not already set)
```

### Verification Commands
```powershell
mvn --version        # Check Maven version
java -version        # Check Java version
mvn help:system      # Print all Java system properties
mvn clean            # Clean the project
mvn compile          # Compile source code
mvn test             # Run tests
mvn install          # Build and install to local repo
```

### Maven Directory Structure
```
C:\Program Files\apache-maven-3.9.6\
├── bin\
│   └── mvn.cmd        # Maven executable
├── conf\
│   └── settings.xml   # Maven configuration
└── lib\               # Maven libraries

C:\Users\Asus\.m2\
├── repository\        # Local Maven repository (dependencies)
└── settings.xml       # User Maven settings (create if needed)
```

---

## After Installation

Once Maven is installed, run these commands:

```powershell
# Navigate to project
cd D:\Desktop\paypal_clone

# Build all modules
mvn clean install

# Navigate to test module
cd test-automation

# Run all tests
mvn test

# Run specific test suite
mvn test -DsuiteXmlFile=testng.xml

# View reports
start target\extent-reports\ExtentReport.html
```

---

## Alternative: Use Maven Wrapper (mvnw)

If you don't want to install Maven globally, you can use Maven Wrapper:

1. Download Maven Wrapper:
   ```powershell
   cd D:\Desktop\paypal_clone
   mvn -N io.takari:maven:wrapper
   ```

2. Use `mvnw.cmd` instead of `mvn`:
   ```powershell
   .\mvnw.cmd clean install
   .\mvnw.cmd test
   ```

---

## Additional Resources

- **Maven Official Documentation:** https://maven.apache.org/guides/
- **Maven in 5 Minutes:** https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html
- **Maven Getting Started:** https://maven.apache.org/guides/getting-started/

---

**Installation Time:** ~15 minutes  
**First Build Time:** ~20-30 minutes (downloads dependencies)  
**Subsequent Builds:** ~2-5 minutes

---

**Next Steps After Installation:**
1. ✅ Verify Maven installation
2. ✅ Run `mvn clean install` from project root
3. ✅ Run `mvn test` from test-automation directory
4. ✅ Check test reports in `target/extent-reports/`
5. ✅ Ready for Akamai SDET interview!

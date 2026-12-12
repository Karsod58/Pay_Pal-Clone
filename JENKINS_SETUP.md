# Jenkins Setup Guide for Windows

## Prerequisites

- Java 17 JDK installed
- Maven installed
- Git installed
- Windows OS

## Step 1: Install Java 17 JDK

1. Download Java 17 JDK from [Oracle](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) or [Adoptium](https://adoptium.net/)
2. Run the installer
3. Set JAVA_HOME environment variable:
   ```
   JAVA_HOME=C:\Program Files\Java\jdk-17
   ```
4. Add to PATH:
   ```
   %JAVA_HOME%\bin
   ```
5. Verify:
   ```
   java -version
   ```

## Step 2: Download Jenkins

1. Download jenkins.war from [Jenkins Downloads](https://www.jenkins.io/download/)
2. Create a directory: `C:\Jenkins`
3. Move `jenkins.war` to `C:\Jenkins`

## Step 3: Start Jenkins

Open Command Prompt or PowerShell and run:

```bash
cd C:\Jenkins
java -jar jenkins.war --httpPort=8090
```

Jenkins will start on port 8090 (we use 8090 to avoid conflict with API Gateway on 8080).

## Step 4: Initial Setup

1. Open browser and navigate to: `http://localhost:8090`
2. Get the initial admin password from:
   ```
   C:\Users\<YourUsername>\.jenkins\secrets\initialAdminPassword
   ```
3. Copy and paste the password
4. Click "Install suggested plugins"
5. Wait for plugins to install
6. Create admin user:
   - Username: admin
   - Password: (choose a secure password)
   - Full name: Admin User
   - Email: your@email.com
7. Click "Save and Continue"
8. Keep default Jenkins URL: `http://localhost:8090/`
9. Click "Start using Jenkins"

## Step 5: Install Required Plugins

1. Navigate to "Manage Jenkins" → "Plugin Manager"
2. Click on "Available plugins" tab
3. Search and install:
   - **Maven Integration Plugin**
   - **Pipeline Plugin** (usually pre-installed)
   - **Git Plugin** (usually pre-installed)
   - **TestNG Results Plugin**
   - **HTML Publisher Plugin**
   - **Blue Ocean** (optional, for better UI)

4. Click "Download now and install after restart"
5. Check "Restart Jenkins when installation is complete"

## Step 6: Configure Maven

1. Go to "Manage Jenkins" → "Global Tool Configuration"
2. Scroll to "Maven" section
3. Click "Add Maven"
4. Configuration:
   - Name: `Maven-3.9.6`
   - Install automatically: Check
   - Version: Select latest 3.9.x
5. Click "Save"

## Step 7: Configure JDK

1. In "Global Tool Configuration"
2. Scroll to "JDK" section
3. Click "Add JDK"
4. Configuration:
   - Name: `JDK-17`
   - Uncheck "Install automatically"
   - JAVA_HOME: `C:\Program Files\Java\jdk-17` (your JDK path)
5. Click "Save"

## Step 8: Create Pipeline Jobs

### Master Pipeline (Orchestrator)

1. Click "New Item"
2. Enter name: `PayPal-Clone-Master-Pipeline`
3. Select "Pipeline"
4. Click "OK"
5. Configuration:
   - Description: "Master pipeline for all PayPal Clone services"
   - Pipeline section:
     - Definition: "Pipeline script from SCM"
     - SCM: Git
     - Repository URL: `file:///D:/Desktop/paypal_clone` (or your Git URL)
     - Script Path: `Jenkinsfile`
6. Click "Save"

### Individual Service Pipelines

Repeat for each service:

1. Click "New Item"
2. Enter name: `User-Service-Pipeline`
3. Select "Pipeline"
4. Configuration:
   - Pipeline:
     - Definition: "Pipeline script from SCM"
     - SCM: Git
     - Repository URL: `file:///D:/Desktop/paypal_clone`
     - Script Path: `jenkins/Jenkinsfile.user-service`
5. Click "Save"

Create similar pipelines for:
- `Wallet-Service-Pipeline` → `jenkins/Jenkinsfile.wallet-service`
- `Transaction-Service-Pipeline` → `jenkins/Jenkinsfile.transaction-service`
- `Notification-Service-Pipeline` → `jenkins/Jenkinsfile.notification-service`
- `Reward-Service-Pipeline` → `jenkins/Jenkinsfile.reward-service`
- `API-Gateway-Pipeline` → `jenkins/Jenkinsfile.api-gateway`
- `Test-Automation-Pipeline` → `jenkins/Jenkinsfile.test-automation`

## Step 9: Run Your First Build

1. Click on `PayPal-Clone-Master-Pipeline`
2. Click "Build Now"
3. Watch the build progress in "Build History"
4. Click on the build number (e.g., #1)
5. Click "Console Output" to see logs

## Step 10: View Test Reports

After a successful build:

1. Go to the build page
2. Click "Test Automation Report" (HTML Publisher)
3. View Extent Reports with beautiful HTML output
4. Click "Test Result" to see TestNG results

## Running Jenkins as Windows Service

For production, run Jenkins as a Windows service:

1. Download `jenkins.exe` from Jenkins downloads
2. Place in `C:\Jenkins`
3. Create `jenkins.xml` configuration file
4. Install service:
   ```
   jenkins.exe install
   ```
5. Start service:
   ```
   net start jenkins
   ```
6. Stop service:
   ```
   net stop jenkins
   ```

Alternatively, use Task Scheduler:
1. Open Task Scheduler
2. Create Basic Task
3. Name: "Jenkins Server"
4. Trigger: "When computer starts"
5. Action: "Start a program"
6. Program: `java`
7. Arguments: `-jar C:\Jenkins\jenkins.war --httpPort=8090`
8. Start in: `C:\Jenkins`

## Troubleshooting

### Port Already in Use

If port 8090 is in use, change to different port:
```bash
java -jar jenkins.war --httpPort=8095
```

### Java Version Issues

Ensure Java 17 is being used:
```bash
java -version
```

If multiple Java versions installed, use full path:
```bash
"C:\Program Files\Java\jdk-17\bin\java.exe" -jar jenkins.war --httpPort=8090
```

### Maven Not Found

1. Check Maven installation:
   ```
   mvn -version
   ```
2. If not found, download from [Maven Downloads](https://maven.apache.org/download.cgi)
3. Extract to `C:\apache-maven-3.9.6`
4. Add to PATH: `C:\apache-maven-3.9.6\bin`

### Git Not Found

1. Download Git from [Git for Windows](https://git-scm.com/download/win)
2. Install with default options
3. Restart Jenkins

### Build Fails with "mvn not found"

In Jenkinsfile, ensure tools section is configured:
```groovy
tools {
    maven 'Maven-3.9.6'
    jdk 'JDK-17'
}
```

## Best Practices

1. **Backup Jenkins Home**: `C:\Users\<YourUsername>\.jenkins`
2. **Use Git for Jenkinsfiles**: Version control your pipeline scripts
3. **Enable Security**: Configure proper authentication and authorization
4. **Regular Updates**: Keep Jenkins and plugins updated
5. **Monitor Disk Space**: Jenkins builds can consume disk space
6. **Schedule Builds**: Use cron syntax for scheduled builds
7. **Email Notifications**: Configure SMTP for build notifications

## Useful Commands

```bash
# Start Jenkins
java -jar jenkins.war --httpPort=8090

# Start with custom workspace
java -Duser.home=C:\Jenkins -jar jenkins.war --httpPort=8090

# Check Jenkins version
java -jar jenkins.war --version

# Start in debug mode
java -jar jenkins.war --httpPort=8090 --debug
```

## Access URLs

- Jenkins Dashboard: `http://localhost:8090`
- Jenkins CLI: `http://localhost:8090/cli`
- Manage Jenkins: `http://localhost:8090/manage`
- Create New Job: `http://localhost:8090/view/all/newJob`

## Next Steps

1. Configure webhooks for automatic builds on Git push
2. Set up email notifications for build failures
3. Configure build triggers (SCM polling, webhooks)
4. Create multibranch pipelines for feature branches
5. Integrate with SonarQube for code quality
6. Set up artifact archiving
7. Configure build retention policies

## References

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Plugin Index](https://plugins.jenkins.io/)

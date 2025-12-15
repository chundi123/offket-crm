# How to Restart Spring Boot Application

## Method 1: If Running in Terminal/Command Prompt

### Windows (PowerShell/CMD):
1. **Find the terminal window** where Spring Boot is running
2. **Press `Ctrl + C`** to stop the application
3. **Wait for it to stop** (you'll see "Process finished" or similar)
4. **Restart it** with:
   ```bash
   cd c:\Users\CHANR\Downloads\crm
   mvn spring-boot:run
   ```

---

## Method 2: If Running in Background/Service

### Stop the process:
```powershell
# Find Java processes
Get-Process -Name java

# Stop all Java processes (be careful - this stops ALL Java apps)
Get-Process -Name java | Stop-Process -Force
```

### Start it again:
```powershell
cd c:\Users\CHANR\Downloads\crm
mvn spring-boot:run
```

---

## Method 3: Using the Batch Script

If you have `start-crm.bat`:
1. **Close any running instances** (Ctrl+C in terminal or kill Java process)
2. **Double-click** `start-crm.bat` or run:
   ```bash
   start-crm.bat
   ```

---

## Method 4: If Running in IDE (IntelliJ IDEA / Eclipse / VS Code)

### IntelliJ IDEA:
1. **Click the Stop button** (red square) in the toolbar
2. **Or press `Ctrl + F2`**
3. **Click the Run button** (green play) or press `Shift + F10`

### Eclipse:
1. **Right-click on the application** in the Servers/Console view
2. **Click "Terminate"**
3. **Right-click again** and select "Run As" → "Spring Boot App"

### VS Code:
1. **Stop the running task**: `Ctrl + C` in the terminal
2. **Run again**: Press `F5` or use the Run button

---

## Quick Restart Commands

### PowerShell (One-liner):
```powershell
Get-Process -Name java -ErrorAction SilentlyContinue | Stop-Process -Force; Start-Sleep -Seconds 2; cd c:\Users\CHANR\Downloads\crm; mvn spring-boot:run
```

### Or use this script:
```powershell
# Stop
Get-Process -Name java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 3

# Start
cd c:\Users\CHANR\Downloads\crm
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PWD'; mvn spring-boot:run"
```

---

## Verify It's Running

After restarting, check:
1. **Look for** "Started CrmApplication" in the console
2. **Check the port**: Open browser to `http://localhost:8081/actuator/health`
3. **Check logs** for any errors

---

## Common Issues

### Port Already in Use:
```powershell
# Find what's using port 8081
netstat -ano | findstr :8081

# Kill that process (replace PID with the number from above)
taskkill /PID <PID> /F
```

### Maven Not Found:
Make sure Maven is installed and in your PATH:
```powershell
mvn --version
```

---

## Recommended: Use a New Terminal Window

1. **Open a new PowerShell/CMD window**
2. **Navigate to project**:
   ```bash
   cd c:\Users\CHANR\Downloads\crm
   ```
3. **Run**:
   ```bash
   mvn spring-boot:run
   ```

This way you can keep the old terminal open to see previous logs if needed.


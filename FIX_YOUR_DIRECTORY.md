# 🔧 Fix: "Script not found" Error

## Problem
You're in the wrong directory! The script is in the project folder, but you're in your home directory.

## ✅ Solution: Use These Commands

### Option 1: Navigate First (Recommended)

**Step 1:** Navigate to the project folder:
```powershell
cd C:\Users\CHANR\Downloads\crm
```

**Step 2:** Run the setup:
```powershell
.\setup-config.ps1
```

---

### Option 2: Use the Batch File (Easiest!)

Just double-click this file:
- **`RUN_SETUP.bat`** - This will automatically navigate and run setup

Or run it from anywhere:
```cmd
C:\Users\CHANR\Downloads\crm\RUN_SETUP.bat
```

---

### Option 3: Run from Current Location

If you're in `C:\Users\CHANR`, run:

```powershell
cd Downloads\crm
.\setup-config.ps1
```

---

## ✅ Quick Fix Commands

**Copy and paste these commands one by one:**

```powershell
cd C:\Users\CHANR\Downloads\crm
.\setup-config.ps1
```

---

## 🎯 After Setup

Once setup is complete, to start the application:

**Option 1:** Double-click `START_CRM.bat`

**Option 2:** Run these commands:
```powershell
cd C:\Users\CHANR\Downloads\crm
.\start-crm-with-config.ps1
```

---

**That's it!** Just make sure you're in the `crm` folder first! 🚀


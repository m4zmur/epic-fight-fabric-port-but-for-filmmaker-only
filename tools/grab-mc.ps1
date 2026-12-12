param(
    [string]$Out = "C:\Users\Mazmur\AppData\Local\Temp\opencode\mc_shot.png",
    [string]$Keys = "F5"
)

Add-Type -AssemblyName System.Windows.Forms,System.Drawing
Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;
public class GrabMc {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern IntPtr SetFocus(IntPtr h);
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, IntPtr p);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("user32.dll")] public static extern void keybd_event(byte vk, byte sc, uint f, UIntPtr e);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int c);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool EnumWindows(EnumWindowsProc cb, IntPtr l);
    [DllImport("user32.dll")] public static extern int GetWindowText(IntPtr h, StringBuilder t, int c);
    [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
    public struct RECT { public int Left, Top, Right, Bottom; }
    public delegate bool EnumWindowsProc(IntPtr h, IntPtr l);
}
"@

$script:hit = [IntPtr]::Zero
$cb = [GrabMc+EnumWindowsProc]{
    param($h, $l)
    if (-not [GrabMc]::IsWindowVisible($h)) { return $true }
    $sb = New-Object System.Text.StringBuilder 512
    [void][GrabMc]::GetWindowText($h, $sb, 512)
    if ($sb.ToString() -like '*Minecraft*') { $script:hit = $h; return $false }
    return $true
}
[void][GrabMc]::EnumWindows($cb, [IntPtr]::Zero)
if ($script:hit -eq [IntPtr]::Zero) { Write-Host "no minecraft window"; exit 1 }

[void][GrabMc]::ShowWindow($script:hit, 3)
Start-Sleep -Seconds 2
$fg = [GrabMc]::GetForegroundWindow()
$fgT = [GrabMc]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
$appT = [GrabMc]::GetWindowThreadProcessId($script:hit, [IntPtr]::Zero)
[void][GrabMc]::AttachThreadInput($appT, $fgT, $true)
[void][GrabMc]::BringWindowToTop($script:hit)
[void][GrabMc]::SetForegroundWindow($script:hit)
[void][GrabMc]::SetFocus($script:hit)
Start-Sleep -Milliseconds 400
[void][GrabMc]::AttachThreadInput($appT, $fgT, $false)

$map = @{ "F1" = 0x70; "F2" = 0x71; "F3" = 0x72; "F5" = 0x74; "F6" = 0x75; "E" = 0x45; "SPACE" = 0x20 }
foreach ($name in ($Keys -split ',')) {
    $n = $name.Trim().ToUpper()
    if (-not $map.ContainsKey($n)) { continue }
    $vk = $map[$n]
    [GrabMc]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    [GrabMc]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 500
}

Start-Sleep -Seconds 2
$r = New-Object GrabMc+RECT
[void][GrabMc]::GetWindowRect($script:hit, [ref]$r)
$w = $r.Right - $r.Left
$h2 = $r.Bottom - $r.Top
$bmp = New-Object System.Drawing.Bitmap $w, $h2
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($r.Left, $r.Top, 0, 0, (New-Object System.Drawing.Size($w, $h2)))
$bmp.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()
Write-Host $Out

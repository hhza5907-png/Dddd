#!/system/bin/sh

echo "========================================"
echo "   SYSTEM & NETWORK DIAGNOSTIC SUITE    "
echo "========================================"
echo "Time: $(date)"
echo "User: $(id)"
echo ""

echo "[1] DEVICE & OS INFO"
echo "----------------------------------------"
echo "Model       : $(getprop ro.product.manufacturer) $(getprop ro.product.model)"
echo "Android Ver : $(getprop ro.build.version.release) (SDK $(getprop ro.build.version.sdk))"
echo "Security Patch: $(getprop ro.build.version.security_patch)"
echo "ABI/Arch    : $(getprop ro.product.cpu.abi)"
echo "Kernel      : $(uname -r)"
echo "Build ID    : $(getprop ro.build.display.id)"
echo "Operator    : $(getprop gsm.operator.alpha)"
echo ""

echo "[2] UPTIME & MEMORY"
echo "----------------------------------------"
uptime 2>/dev/null || echo "uptime unavailable"
echo ""
if [ -r /proc/meminfo ]; then
    grep -E "MemTotal|MemFree|MemAvailable" /proc/meminfo
fi
echo ""
echo "Storage (/data):"
df -h /data 2>/dev/null | tail -n 1
echo ""

echo "[3] NETWORK INTERFACES & ROUTING"
echo "----------------------------------------"
if command -v ip >/dev/null 2>&1; then
    ip -4 addr show 2>/dev/null | grep -E "inet |^[0-9]+:"
    echo ""
    echo "Routing Table:"
    ip route show 2>/dev/null | head -n 10
elif command -v ifconfig >/dev/null 2>&1; then
    ifconfig 2>/dev/null | grep -E "inet |Link encap|^[a-zA-Z]"
else
    echo "Network tools (ip/ifconfig) not found."
fi
echo ""

echo "[4] DNS & CONNECTIVITY CHECK"
echo "----------------------------------------"
echo "DNS1: $(getprop net.dns1)"
echo "DNS2: $(getprop net.dns2)"
echo ""
echo "Ping 8.8.8.8:"
ping -c 3 -W 2 8.8.8.8 2>/dev/null || echo "Ping failed or blocked."
echo ""

echo "[5] ACTIVE SOCKETS (TCP/UDP)"
echo "----------------------------------------"
if command -v ss >/dev/null 2>&1; then
    ss -tunap 2>/dev/null | head -n 20
elif command -v netstat >/dev/null 2>&1; then
    netstat -tunap 2>/dev/null | head -n 20
elif [ -r /proc/net/tcp ]; then
    echo "Reading /proc/net/tcp (first 10 entries):"
    head -n 11 /proc/net/tcp
else
    echo "Socket info restricted by Android SELinux."
fi
echo ""

echo "[6] ENVIRONMENT & PATH"
echo "----------------------------------------"
echo "PATH: $PATH"
echo "Home: $HOME"
echo "========================================"
echo "           SCAN COMPLETE                "
echo "========================================"

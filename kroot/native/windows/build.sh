set -e; cd "$(dirname "$0")"
mcs -target:library -optimize -codepage:utf8 -r:System.Windows.Forms,System.Drawing,Microsoft.Web.WebView2.Core.dll,Microsoft.Web.WebView2.WinForms.dll -out:KrootUI.dll ui.cs
R=""; for f in KrootUI.dll Microsoft.Web.WebView2.Core.dll Microsoft.Web.WebView2.WinForms.dll loader-*.dll; do R="$R -resource:$f,$f"; done
mcs -target:winexe -platform:anycpu -optimize -codepage:utf8 -win32icon:app.ico $R -r:System.Windows.Forms,System.Drawing -out:../kroot-net.exe app.cs

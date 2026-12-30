using System;using System.Diagnostics;using System.Drawing;using System.IO;using System.Reflection;using System.Threading;using System.Windows.Forms;
[assembly:System.Runtime.Versioning.TargetFramework(".NETFramework,Version=v4.6.2",FrameworkDisplayName="")][assembly:AssemblyTitle("حاسبة كروت النت")][assembly:AssemblyCompany("المبرمج محمد سعيد")][assembly:AssemblyProduct("حاسبة كروت النت")][assembly:AssemblyVersion("1.3.0.0")][assembly:AssemblyFileVersion("1.3.0.0")]
static class Program{
 public static string Dir=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"KrootNet");
 public static byte[] Res(string n){using(var s=Assembly.GetExecutingAssembly().GetManifestResourceStream(n)){if(s==null)return null;var m=new MemoryStream();s.CopyTo(m);return m.ToArray();}}
 static void Put(string n,string path){var b=Res(n);Directory.CreateDirectory(Path.GetDirectoryName(path));if(File.Exists(path)){try{var o=File.ReadAllBytes(path);if(Convert.ToBase64String(o)==Convert.ToBase64String(b))return;}catch{return;}}try{File.WriteAllBytes(path,b);}catch(IOException){if(!File.Exists(path))throw;}}
 [System.Runtime.InteropServices.DllImport("user32.dll")]static extern bool SetProcessDPIAware();
 [STAThread]static void Main(){
  try{SetProcessDPIAware();}catch{}
  Application.EnableVisualStyles();
  try{
   string a=(Environment.GetEnvironmentVariable("PROCESSOR_ARCHITECTURE")??"").ToUpperInvariant();
   a=a=="ARM64"?"arm64":Environment.Is64BitProcess?"x64":"x86";
   string bin=Path.Combine(Dir,"bin-1.3-"+a);
   Put("loader-"+a+".dll",Path.Combine(bin,"WebView2Loader.dll"));
   foreach(var n in new[]{"Microsoft.Web.WebView2.Core.dll","Microsoft.Web.WebView2.WinForms.dll","KrootUI.dll"})Put(n,Path.Combine(bin,n));
   var t=Assembly.LoadFrom(Path.Combine(bin,"KrootUI.dll")).GetType("KrootWindow",true);
   Application.Run((Form)Activator.CreateInstance(t,Dir,bin));
  }catch(Exception x){MessageBox.Show("حصلت مشكلة في فتح البرنامج:\n"+x.Message,"حاسبة كروت النت");}
 }
}

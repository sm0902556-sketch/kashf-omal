using System;using System.Diagnostics;using System.Drawing;using System.IO;using System.Windows.Forms;
using Microsoft.Web.WebView2.Core;using Microsoft.Web.WebView2.WinForms;
public class KrootWindow:Form{
 static void Open(string u){try{Process.Start(new ProcessStartInfo(u){UseShellExecute=true});}catch(Exception x){MessageBox.Show(x.Message);}}
 const string APP="https://sm0902556-sketch.github.io/kashf-omal/kroot/";
 WebView2 w=new WebView2();string bin,dir;
 public KrootWindow(string d,string b){dir=d;bin=b;Text="حاسبة كروت النت - المبرمج محمد سعيد";
  try{Icon=Icon.ExtractAssociatedIcon(Application.ExecutablePath);}catch{}
  float k;using(var g=Graphics.FromHwnd(IntPtr.Zero))k=g.DpiX/96f;
  var a=Screen.PrimaryScreen.WorkingArea;ClientSize=new Size((int)(560*k),Math.Min((int)(860*k),a.Height-60));MinimumSize=new Size((int)(380*k),(int)(480*k));StartPosition=FormStartPosition.CenterScreen;
  w.Dock=DockStyle.Fill;Controls.Add(w);Load+=Start;}
 // حفظ الفاتورة، ومعاها نسخة في الحافظة عشان تتلزق في واتساب
 public static string Bill(string msg){
  var p=msg.Split(new[]{'|'},3);if(p.Length!=3)return "";
  try{
   string n=p[1];foreach(var ch in Path.GetInvalidFileNameChars())n=n.Replace(ch,' ');
   string d=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.MyDocuments),"فواتير كروت النت");Directory.CreateDirectory(d);
   string f=Path.Combine(d,n);File.WriteAllBytes(f,Convert.FromBase64String(p[2]));
   if(p[0]!="wa"){Reveal(f);return "الفاتورة اتحفظت في المستندات، فولدر فواتير كروت النت";}
   bool ok=true;try{var l=new System.Collections.Specialized.StringCollection();l.Add(f);Clipboard.SetFileDropList(l);}catch(Exception){ok=false;Reveal(f);}
   bool app=false;try{using(var k=Microsoft.Win32.Registry.ClassesRoot.OpenSubKey("whatsapp"))app=k!=null;}catch(Exception){}
   Open(app?"whatsapp://":"https://web.whatsapp.com/");
   return ok?"افتح المحادثة في واتساب ودوس Ctrl+V، والفاتورة هتنزل":"اسحب ملف الفاتورة على محادثة واتساب";
  }catch(Exception x){return "الفاتورة ما اتحفظتش: "+x.Message;}
 }
 string Data(){return Path.Combine(dir,"data.json");}
 string Saved(){try{var j=File.ReadAllText(Data());return j.StartsWith("{")?"window.KrootSaved="+j+";":"";}catch(Exception){return "";}}
 void Put(string j){try{var t=Data()+".tmp";File.WriteAllText(t,j);if(File.Exists(Data()))File.Replace(t,Data(),null);else File.Move(t,Data());}catch(Exception){}}
 static void Reveal(string f){try{Process.Start("explorer.exe","/select,\""+f+"\"");}catch(Exception){}}
 async void Start(object s,EventArgs e){
  try{
   CoreWebView2Environment.SetLoaderDllFolderPath(bin);
   var env=await CoreWebView2Environment.CreateAsync(null,Path.Combine(dir,"data"));
   await w.EnsureCoreWebView2Async(env);
   var c=w.CoreWebView2;c.Settings.AreDevToolsEnabled=false;c.Settings.IsStatusBarEnabled=false;
   await c.AddScriptToExecuteOnDocumentCreatedAsync("window.KrootWin=4;"+Saved());
   c.NavigationStarting+=(o,n)=>{if(!n.Uri.StartsWith(APP)&&!n.Uri.StartsWith("data:")&&n.Uri!="about:blank")n.Cancel=true;};
   c.NavigationCompleted+=(o,n)=>{if(!n.IsSuccess&&n.WebErrorStatus!=CoreWebView2WebErrorStatus.OperationCanceled&&c.Source.StartsWith(APP))c.NavigateToString("<html dir=rtl><meta charset=utf-8><body style='font:18px Segoe UI,Tahoma;text-align:center;padding:90px 24px'><h2>محتاج نت أول مرة بس</h2><p>افتح النت ودوس جرب تاني. بعد كده البرنامج هيفتح من غير نت.</p><a style='display:inline-block;background:#0b5563;color:#fff;padding:14px 30px;border-radius:12px;text-decoration:none' href='"+APP+"'>جرب تاني</a>");};
   c.NewWindowRequested+=(o,n)=>{n.Handled=true;if(n.Uri.StartsWith("https://wa.me/")||n.Uri.StartsWith("https://raw.githubusercontent.com/sm0902556-sketch/kashf-omal/main/kroot/"))Open(n.Uri);};
   c.WebMessageReceived+=(o,m)=>{var t=m.TryGetWebMessageAsString();if(t.StartsWith("put|"))Put(t.Substring(4));else c.PostWebMessageAsString(Bill(t));};
   c.Navigate(APP);
  }catch(Exception){ // مفيش WebView2 على الجهاز: افتح في المتصفح
   Hide();Open(APP);Close();
  }
 }
}

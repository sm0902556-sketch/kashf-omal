package com.msaeed.kroot;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
// بيدي واتساب صلاحية يقرا الفاتورة بس
public class BillProvider extends ContentProvider {
  File file(Uri u) { return new File(new File(getContext().getCacheDir(), "bills"), new File(u.getLastPathSegment()).getName()); }
  @Override public boolean onCreate() { return true; }
  @Override public String getType(Uri u) { return "application/pdf"; }
  @Override public ParcelFileDescriptor openFile(Uri u, String m) throws FileNotFoundException { return ParcelFileDescriptor.open(file(u), ParcelFileDescriptor.MODE_READ_ONLY); }
  @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
    if (p == null) p = new String[]{"_display_name", "_size"};
    MatrixCursor c = new MatrixCursor(p); Object[] r = new Object[p.length]; File f = file(u);
    for (int i = 0; i < p.length; i++) r[i] = "_display_name".equals(p[i]) ? f.getName() : "_size".equals(p[i]) ? (Object) f.length() : null;
    c.addRow(r); return c;
  }
  @Override public Uri insert(Uri u, ContentValues v) { return null; }
  @Override public int delete(Uri u, String s, String[] a) { return 0; }
  @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}

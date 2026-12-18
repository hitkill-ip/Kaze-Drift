import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
if "val linhaPedais" not in t:
    t = t.replace("  setContentView(root)", "  val linhaPedais = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL; gravity=Gravity.BOTTOM or Gravity.CENTER; addView(btnFreio); addView(btnAcel) }\n  linhaPedais.visibility=View.GONE\n  root.addView(linhaPedais, FrameLayout.LayoutParams(-1,-2).apply{ gravity=Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin=dp(16) })\n  setContentView(root)")
p.write_text(t)
print("fix9 ok")

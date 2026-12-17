import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# 1. Painel começa escondido
t = t.replace("root.addView(painel,", "painel.visibility=android.view.View.GONE\n root.addView(painel,")
# 2. Botao AUTO vai pro cantinho, fora do painel
t = t.replace("val linha = LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;addView(btnMenos);addView(btnAuto);addView(btnMais)}", "val linha = LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;addView(btnMenos);addView(btnMais)}\n root.addView(btnAuto, FrameLayout.LayoutParams(-2,-2).apply{gravity=Gravity.TOP or Gravity.END;topMargin=dp(8);rightMargin=dp(8)})")
# 3. Quando iniciar, mostra painel
t = t.replace("btnIniciar.setOnClickListener{ som.iniciar();", "btnIniciar.setOnClickListener{ painel.visibility=android.view.View.VISIBLE; som.iniciar();")
# 4. Se for AUTO esconde + -, se for MANUAL mostra
t = t.replace('btnAuto.setOnClickListener{fisica.automatico=!fisica.automatico;', 'btnAuto.setOnClickListener{fisica.automatico=!fisica.automatico; btnMais.visibility=if(fisica.automatico) android.view.View.GONE else android.view.View.VISIBLE; btnMenos.visibility=if(fisica.automatico) android.view.View.GONE else android.view.View.VISIBLE;')
# 5. Comeca em AUTO, entao esconde + - no inicio
t = t.replace("painel.visibility=android.view.View.GONE", "btnMais.visibility=android.view.View.GONE; btnMenos.visibility=android.view.View.GONE; painel.visibility=android.view.View.GONE")
p.write_text(t)
print("fix5 ok")

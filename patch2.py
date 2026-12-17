import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
ui = '''
 val txtVel = TextView(this).apply{text="0 km/h";textSize=28f;setTextColor(Color.WHITE);gravity=Gravity.CENTER}
 val txtMarcha = TextView(this).apply{text="1a | AUTO";textSize=18f;setTextColor(Color.YELLOW);gravity=Gravity.CENTER}
 val btnMais = Button(this).apply{text="+";textSize=22f}
 val btnMenos = Button(this).apply{text="-";textSize=22f}
 val btnAuto = Button(this).apply{text="AUTO";textSize=16f}
 val linha = LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;addView(btnMenos);addView(btnAuto);addView(btnMais)}
 val painel = LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;addView(txtVel);addView(txtMarcha);addView(linha)}
 root.addView(painel, FrameLayout.LayoutParams(-1,-2).apply{gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL;topMargin=dp(16)})
 btnMais.setOnClickListener{fisica.subirMarcha()}
 btnMenos.setOnClickListener{fisica.descerMarcha()}
 btnAuto.setOnClickListener{fisica.automatico=!fisica.automatico; btnAuto.text=if(fisica.automatico)"AUTO" else "MANUAL"}
 val h = android.os.Handler(mainLooper)
 val upd = object:Runnable{override fun run(){fisica.atualizar(true,0.016f); som.rpm=fisica.rpm; som.marcha=fisica.marcha; som.velocidade=fisica.velocidade; txtVel.text=fisica.velocidade.toInt().toString()+" km/h"; txtMarcha.text=fisica.marcha.toString()+"a | "+if(fisica.automatico)"AUTO" else "MANUAL"; h.postDelayed(this,16)}}
 btnIniciar.setOnClickListener{ som.iniciar(); h.post(upd) }
'''
t = t.replace("return root", ui + "\n return root")
p.write_text(t)
print("patch2 ok")

package com.example.exercicio2agua;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private AguaViewModel vm;

    private EditText edtPeso;
    private Button btnCalcular;
    private TextView tvTomados, tvFaltando;
    private ImageButton btnLimpar;
    private ImageButton[] botoesCopos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new ViewModelProvider(this).get(AguaViewModel.class);
        if (savedInstanceState != null) {
            vm.restaurarDoBundle(savedInstanceState);
        }

        edtPeso = findViewById(R.id.edt_peso);
        btnCalcular = findViewById(R.id.btn_calcular);
        tvTomados = findViewById(R.id.tv_copos_tomados);
        tvFaltando = findViewById(R.id.tv_copos_faltando);
        btnLimpar = findViewById(R.id.btn_limpar);

        int[] ids = {
                R.id.img_copo_1, R.id.img_copo_2, R.id.img_copo_3, R.id.img_copo_4,
                R.id.img_copo_5, R.id.img_copo_6, R.id.img_copo_7, R.id.img_copo_8,
                R.id.img_copo_9, R.id.img_copo_10, R.id.img_copo_11, R.id.img_copo_12,
                R.id.img_copo_13, R.id.img_copo_14, R.id.img_copo_15, R.id.img_copo_16
        };
        botoesCopos = new ImageButton[ids.length];
        for (int i = 0; i < ids.length; i++) {
            botoesCopos[i] = findViewById(ids[i]);
            final int idx = i;
            botoesCopos[i].setImageResource(R.drawable.copo);

            botoesCopos[i].setOnClickListener(v -> {
                if (vm.ehIndiceClicavel(idx)) {
                    vm.registrarCopo();
                    desenharTodosCopos();
                    atualizarResumo();
                }
            });
        }

        edtPeso.setText(String.valueOf((int) vm.getPesoKg()));

        btnCalcular.setOnClickListener(v -> {
            double peso = lerPesoSeguro(edtPeso.getText().toString()); //evita travar se o user digitar virgula etc
            vm.setPesoKg(peso);
            vm.recalcularMeta();
            atualizarResumo();
            Toast.makeText(
                    this, //mensagem mostrando a quantidade que deve ser bebida
                    "Meta: " + vm.getMetaMl() + " mL (" + vm.getMetaCopos()
                            + " copos de " + AguaViewModel.ML_POR_COPO + " mL)",
                    Toast.LENGTH_SHORT //nada feito no hard code pra funcionar com as constantes
            ).show();
        });

        btnLimpar.setOnClickListener(v -> {
            vm.zerarTomados();
            desenharTodosCopos();
            atualizarResumo();
        });

        desenharTodosCopos();
        atualizarResumo();
    }

    private double lerPesoSeguro(String txt) { //evita travar se o user digitar virgula etc
        try {
            return Double.parseDouble(txt.replace(',', '.'));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void desenharTodosCopos() {
        for (int i = 0; i < botoesCopos.length; i++) {
            desenharCopo(i);
        }
    }

    private void desenharCopo(int i) {
        ImageView img = botoesCopos[i];
        boolean colorido = vm.estaColoridoNaUI(i);
        aplicarFiltroCinza(img, !colorido);

        botoesCopos[i].setEnabled(vm.ehIndiceClicavel(i));
    }

    private void aplicarFiltroCinza(ImageView img, boolean deixarCinza) {
        if (deixarCinza) {
            android.graphics.ColorMatrix m = new android.graphics.ColorMatrix();
            m.setSaturation(0f); //filtro de cor que deixa a img cinza
            img.setColorFilter(new android.graphics.ColorMatrixColorFilter(m));
        } else {
            img.clearColorFilter();
        }
    }

    private void atualizarResumo() {
        tvTomados.setText(String.valueOf(vm.getTotalTomados()));
        tvFaltando.setText(String.valueOf(vm.getFaltando()));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        vm.salvarNoBundle(outState);
    }
}

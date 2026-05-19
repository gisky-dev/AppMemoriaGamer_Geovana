package br.com.curso.memoria;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Controles de estado das seleções de cartas
    private ImageButton primeiraCarta = null;
    private ImageButton segundaCarta = null;
    private boolean aguardando = false; // Bloqueia cliques rápidos durante o delay
    private int paresEncontrados = 0;

    private TextView txtStatus;

    // Listas para gerenciar dinamicamente as referências de tela e valores
    private final List<ImageButton> cards = new ArrayList<>();
    private final List<String> tags = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vinculando componentes de texto e ações
        txtStatus = findViewById(R.id.txt_status);
        Button btnReiniciar = findViewById(R.id.btn_reiniciar);
        btnReiniciar.setOnClickListener(v -> reiniciarJogo());

        // 1. Inicializando as referências das 8 cartas do tabuleiro
        cards.add(findViewById(R.id.card1));
        cards.add(findViewById(R.id.card2));
        cards.add(findViewById(R.id.card3));
        cards.add(findViewById(R.id.card4));
        cards.add(findViewById(R.id.card5));
        cards.add(findViewById(R.id.card6));
        cards.add(findViewById(R.id.card7));
        cards.add(findViewById(R.id.card8));

        // 2. Definindo a lista de figuras (4 pares = 8 elementos idênticos às imagens em drawable)
        tags.add("poke_pikachu");
        tags.add("poke_charmander");
        tags.add("poke_squirtle");
        tags.add("poke_bulbasaur");
        tags.add("poke_pikachu");
        tags.add("poke_charmander");
        tags.add("poke_squirtle");
        tags.add("poke_bulbasaur");

        // Dá o pontapé inicial no jogo
        iniciarJogo();
    }

    /**
     * Reseta as pontuações, embaralha o tabuleiro e redefine as cartas
     */
    private void iniciarJogo() {
        paresEncontrados = 0;
        txtStatus.setText("Encontre os pares!");

        // Embaralha as figuras aleatoriamente
        Collections.shuffle(tags);

        // Configura cada ImageButton individualmente
        for (int i = 0; i < cards.size(); i++) {
            ImageButton card = cards.get(i);

            // Atribui a identidade secreta (tag) para a carta
            card.setTag(tags.get(i));

            card.setEnabled(true); // Garante que a carta possa ser clicada
            card.setImageResource(R.drawable.card_back); // Mostra o verso

            // Configura o ouvinte de clique
            card.setOnClickListener(v -> aoClicarNaCarta(card));
        }
    }

    /**
     * Executa a regra ao clicar em uma carta
     */
    private void aoClicarNaCarta(ImageButton carta) {
        // Ignora cliques se o jogo estiver aguardando o delay de erro
        // ou se o usuário clicar duas vezes seguidas na mesma carta
        if (aguardando || carta == primeiraCarta) return;

        revelarCarta(carta);

        if (primeiraCarta == null) {
            // Primeiro clique da jogada
            primeiraCarta = carta;
        } else {
            // Segundo clique da jogada: realiza a verificação
            segundaCarta = carta;
            verificarPar();
        }
    }

    /**
     * Mudar a imagem do ImageButton para revelar o personagem baseado na tag
     */
    private void revelarCarta(ImageButton carta) {
        String tag = (String) carta.getTag();
        switch (tag) {
            case "poke_pikachu":
                carta.setImageResource(R.drawable.poke_pikachu);
                break;
            case "poke_charmander":
                carta.setImageResource(R.drawable.poke_charmander);
                break;
            case "poke_squirtle":
                carta.setImageResource(R.drawable.poke_squirtle);
                break;
            case "poke_bulbasaur":
                carta.setImageResource(R.drawable.poke_bulbasaur);
                break;
        }
    }

    /**
     * Verifica se os dois cards revelados são um par idêntico
     */
    private void verificarPar() {
        if (primeiraCarta.getTag().equals(segundaCarta.getTag())) {
            // SUCESSO: Par encontrado!
            paresEncontrados++;

            // Trava as cartas para não receberem mais cliques
            primeiraCarta.setEnabled(false);
            segundaCarta.setEnabled(false);

            Toast.makeText(this, "Par encontrado! 🎉", Toast.LENGTH_SHORT).show();

            resetarSelecao();
            verificarVitoria();
        } else {
            // ERRO: Cartas diferentes. Aguarda 800ms antes de virá-las de volta
            aguardando = true;

            new Handler().postDelayed(() -> {
                // Vira de volta para o verso
                primeiraCarta.setImageResource(R.drawable.card_back);
                segundaCarta.setImageResource(R.drawable.card_back);

                resetarSelecao();
                aguardando = false; // Libera novos cliques
            }, 800);
        }
    }

    /**
     * Valida se todos os pares foram achados
     */
    private void verificarVitoria() {
        if (paresEncontrados == 4) {
            txtStatus.setText("🏆 VOCÊ É UM MESTRE!");
            Toast.makeText(this, "Incrível! Você encontrou todos os pares! 🎮", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Limpa as referências das cartas selecionadas na rodada
     */
    private void resetarSelecao() {
        primeiraCarta = null;
        segundaCarta = null;
    }

    /**
     * Reinicia a partida do zero
     */
    private void reiniciarJogo() {
        resetarSelecao();
        aguardando = false;
        iniciarJogo();
    }
}

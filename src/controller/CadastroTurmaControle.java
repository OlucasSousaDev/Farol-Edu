package controller;

import persistencia.Feedback;
import persistencia.TurmaTXT;
import view.panelCadastroTurma;

public class CadastroTurmaControle {

    private final panelCadastroTurma cTurma;
    private TurmaTXT turmaTXT;
    public CadastroTurmaControle(panelCadastroTurma cTurma,TurmaTXT turmaTXT) {
        this.cTurma = cTurma;
        this.turmaTXT=turmaTXT;
        cTurma.getBtnSalvar().addActionListener(e -> Salvar());
    }

    private void Salvar() {
        String nome = cTurma.getTxtNome().getText();
        String ano = cTurma.getTxtAno().getText();
        String dias = cTurma.getTxtdias().getText();
        String nivel = ((String) cTurma.getCbNivelEscolar().getSelectedItem()).trim();

        if (nome.isBlank() || ano.isBlank() || dias.isBlank() || nivel.equals("Selecione")) {
            Feedback.aviso(cTurma, "Preencha todos os campos.");
            return;
        }

        try {
            int diasPrevistos = Integer.parseInt(dias.trim());
            turmaTXT().incluir(nome, ano, diasPrevistos, nivel);
            Feedback.sucesso(cTurma, "Turma cadastrada!");
        } catch (NumberFormatException ex) {
            Feedback.erro(cTurma, "Dias previstos deve ser um número.");
        } catch()
    }
    public String getNome(String nome){
    return nome;
    }
    public String getAno(String ano){
        return ano;
    }
    public String getDias(String dias){ 
        return dias;
    }
    public String getNivel(String nivel){
        return nivel;
    }
}
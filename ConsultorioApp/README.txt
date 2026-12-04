CONSULTA DE INFORMACOES - CONSULTORIO ODONTOLOGICO
Projeto Integrador III-A - Analise e Desenvolvimento de Sistemas

Aluno: José Humberto Curtiço Júnior


DESCRICAO
Aplicacao cliente-servidor em Java, executada em linha de comando, que permite consultar informacoes do consultorio (horarios, procedimentos, orientacoes, formas de acesso e pagamento e contato). A comunicacao entre cliente e servidor
e protegida com TLS 1.2. O sistema nao armazena nem transmite dados de pacientes.


REQUISITOS
- Java JDK 8 ou superior instalado
- NetBeans (opcional)


ARQUIVOS DO PROJETO (ja incluidos, na pasta raiz do projeto)
- src/Servidor.java ........ servidor
- src/Cliente.java ......... cliente (menu e consultas)
- dados.txt ................ informacoes do consultorio
- servidor.p12 ............. certificado do servidor (TLS)
- cliente-truststore.p12 ... certificado em que o cliente confia
- servidor.cer ............. certificado publico do servidor


COMO EXECUTAR NO NETBEANS
1. Abra o projeto no NetBeans.
2. Clique com o botao direito em Servidor.java e escolha "Run File".
   Deve aparecer: "Servidor seguro (TLS) aguardando na porta 5000".
3. Com o servidor ligado, clique com o botao direito em Cliente.java e
   escolha "Run File".
4. Digite o numero da opcao desejada no menu e tecle Enter.
   Para encerrar, digite 0.


OBSERVACOES
- Execute sempre o Servidor antes do Cliente.
- Execute a partir da pasta raiz do projeto (a que contem o dados.txt e os
  arquivos .p12), para que os arquivos sejam encontrados.
- Os certificados incluidos sao de teste e ja estao prontos para uso.

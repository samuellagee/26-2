#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_STR 50
#define MAX_COMBUSTIVEIS 5
#define MAX_COMB_STR 20
#define MAX_LINHA 300

typedef struct {
    int ano;
    int mes;
    int dia;
} Data;

Data parseData(char *s){
    Data d;
    sscanf(s, "%d-%d-%d", &d.ano, &d.mes, &d.dia);
    return d;
}

void formatData(Data d, char *buffer){
    sprintf(buffer, "%02d/%02d/%04d", d.dia, d.mes, d.ano);
}

typedef struct {
    int id;
    char marca[MAX_STR];
    char modelo[MAX_STR];
    int ano;
    char categoria[MAX_STR];
    char combustivel[MAX_COMBUSTIVEIS][MAX_COMB_STR];
    int cilindros;
    double cilindrada;
    char transmissao[MAX_STR];
    char tracao[MAX_STR];
    double consumoCidade;
    double consumoEstrada;
    double co2;
    int turbo;
    Data dataRegistro;
} Veiculo;

static void copiarString(char *destino, char *origem){
    int i;
    for(i = 0; origem[i] != '\0'; i++){
        destino[i] = origem[i];
    }
    destino[i] = '\0';
}

static void separarCombustivel(char *str, char destino[MAX_COMBUSTIVEIS][MAX_COMB_STR]){
    int i = 0, j = 0, k = 0;

    for(k = 0; k < MAX_COMBUSTIVEIS; k++){
        destino[k][0] = '\0';
    }

    k = 0;
    while(str[i] != '\0'){
        if(str[i] == ';'){
            destino[k][j] = '\0';
            k++;
            j = 0;
        }else{
            destino[k][j++] = str[i];
        }
        i++;
    }
    destino[k][j] = '\0';
}

static void formatCombustivel(char combustivel[MAX_COMBUSTIVEIS][MAX_COMB_STR], char *buffer){
    int i, pos = 0;

    for(i = 0; i < MAX_COMBUSTIVEIS && combustivel[i][0] != '\0'; i++){
        pos += sprintf(buffer + pos, "%s", combustivel[i]);
        if(i < MAX_COMBUSTIVEIS - 1 && combustivel[i+1][0] != '\0'){
            pos += sprintf(buffer + pos, ",");
        }
    }
}

Veiculo* parseVeiculo(char *s){
    Veiculo *v = (Veiculo*) malloc(sizeof(Veiculo));
    char copia[MAX_LINHA];
    char *token;
    int i;

    for(i = 0; s[i] != '\0'; i++){
        copia[i] = s[i];
    }
    copia[i] = '\0';

    token = strtok(copia, ",");
    v->id = atoi(token);

    token = strtok(NULL, ",");
    copiarString(v->marca, token);

    token = strtok(NULL, ",");
    copiarString(v->modelo, token);

    token = strtok(NULL, ",");
    v->ano = atoi(token);

    token = strtok(NULL, ",");
    copiarString(v->categoria, token);

    token = strtok(NULL, ",");
    separarCombustivel(token, v->combustivel);

    token = strtok(NULL, ",");
    v->cilindros = atoi(token);

    token = strtok(NULL, ",");
    v->cilindrada = atof(token);

    token = strtok(NULL, ",");
    copiarString(v->transmissao, token);

    token = strtok(NULL, ",");
    copiarString(v->tracao, token);

    token = strtok(NULL, ",");
    v->consumoCidade = atof(token);

    token = strtok(NULL, ",");
    v->consumoEstrada = atof(token);

    token = strtok(NULL, ",");
    v->co2 = atof(token);

    token = strtok(NULL, ",");
    v->turbo = (token[0] == 't');

    token = strtok(NULL, ",");
    v->dataRegistro = parseData(token);

    return v;
}

void formatVeiculo(Veiculo v, char *buffer){
    char bufData[20];
    char bufComb[100];

    formatData(v.dataRegistro, bufData);
    formatCombustivel(v.combustivel, bufComb);

    sprintf(buffer,
            "[%d ## %s ## %s ## %d ## %s ## [%s] ## %d ## %.1f ## %s ## %s ## %.2f ## %.2f ## %.1f ## %s ## %s]",
            v.id, v.marca, v.modelo, v.ano, v.categoria, bufComb,
            v.cilindros, v.cilindrada, v.transmissao, v.tracao,
            v.consumoCidade, v.consumoEstrada, v.co2,
            v.turbo ? "true" : "false", bufData);
}

Veiculo* lerCsv(char *caminhoArquivo, int *n){
    FILE *arquivo = fopen(caminhoArquivo, "r");
    char linha[MAX_LINHA];
    int total = 0;
    int i;
    Veiculo *veiculos;

    if(arquivo == NULL){
        printf("Erro ao ler arquivo\n");
        *n = 0;
        return NULL;
    }

    fgets(linha, MAX_LINHA, arquivo);
    while(fgets(linha, MAX_LINHA, arquivo) != NULL){
        total++;
    }

    veiculos = (Veiculo*) malloc(total * sizeof(Veiculo));

    rewind(arquivo);
    fgets(linha, MAX_LINHA, arquivo);

    i = 0;
    while(fgets(linha, MAX_LINHA, arquivo) != NULL){
        int len = 0;
        Veiculo *v;

        while(linha[len] != '\0') len++;
        if(len > 0 && linha[len-1] == '\n'){
            linha[len-1] = '\0';
        }

        v = parseVeiculo(linha);
        veiculos[i] = *v;
        free(v);
        i++;
    }

    fclose(arquivo);
    *n = total;
    return veiculos;
}
typedef struct NoAN {
    int cor;
    Veiculo elemento;
    struct NoAN *esq, *dir;
} NoAN;

NoAN* raiz;

//cria um no com o veiculo e a cor
NoAN* novoNo(Veiculo x, int cor){
    NoAN* novo = (NoAN*) malloc(sizeof(NoAN));
    novo->cor = cor;
    novo->elemento = x;
    novo->esq = NULL;
    novo->dir = NULL;
    return novo;
}

//cria a arvore vazia
void start(){
    raiz = NULL;
}

//compara o modelo de dois nos
int compararNos(NoAN *a, NoAN *b){
    return strcmp(a->elemento.modelo, b->elemento.modelo);
}

//rotaciona o no para a direita
NoAN* rotacaoDir(NoAN* no){
    NoAN* noEsq = no->esq;
    NoAN* noEsqDir = noEsq->dir;

    noEsq->dir = no;
    no->esq = noEsqDir;

    return noEsq;
}

//rotaciona o no para a esquerda
NoAN* rotacaoEsq(NoAN* no){
    NoAN* noDir = no->dir;
    NoAN* noDirEsq = noDir->esq;

    noDir->esq = no;
    no->dir = noDirEsq;

    return noDir;
}

//rotacao dupla direita-esquerda
NoAN* rotacaoDirEsq(NoAN* no){
    no->dir = rotacaoDir(no->dir);
    return rotacaoEsq(no);
}

//rotacao dupla esquerda-direita
NoAN* rotacaoEsqDir(NoAN* no){
    no->esq = rotacaoEsq(no->esq);
    return rotacaoDir(no);
}

//reequilibra a arvore quando pai e filho estao com a mesma cor
void balancear(NoAN* bisavo, NoAN* avo, NoAN* pai, NoAN* i){
    if(pai->cor == 1){
        if(compararNos(pai, avo) > 0){
            if(compararNos(i, pai) > 0){
                avo = rotacaoEsq(avo);
            }else{
                avo = rotacaoDirEsq(avo);
            }
        }else{
            if(compararNos(i, pai) < 0){
                avo = rotacaoDir(avo);
            }else{
                avo = rotacaoEsqDir(avo);
            }
        }

        if(bisavo == NULL){
            raiz = avo;
        }else if(compararNos(avo, bisavo) < 0){
            bisavo->esq = avo;
        }else{
            bisavo->dir = avo;
        }

        avo->cor = 0;
        avo->esq->cor = 1;
        avo->dir->cor = 1;
    }
}

//insere descendo pela arvore e fragmentando os 4-nos
void inserirRec(Veiculo elemento, NoAN* bisavo, NoAN* avo, NoAN* pai, NoAN* i){
    if(i == NULL){
        if(strcmp(elemento.modelo, pai->elemento.modelo) < 0){
            i = pai->esq = novoNo(elemento, 1);
        }else{
            i = pai->dir = novoNo(elemento, 1);
        }

        if(pai->cor == 1){
            balancear(bisavo, avo, pai, i);
        }
    }else{
        if(i->esq != NULL && i->dir != NULL && i->esq->cor == 1 && i->dir->cor == 1){
            i->cor = 1;
            i->esq->cor = 0;
            i->dir->cor = 0;

            if(i == raiz){
                i->cor = 0;
            }else if(pai->cor == 1){
                balancear(bisavo, avo, pai, i);
            }
        }

        if(strcmp(elemento.modelo, i->elemento.modelo) < 0){
            inserirRec(elemento, avo, pai, i, i->esq);
        }else if(strcmp(elemento.modelo, i->elemento.modelo) > 0){
            inserirRec(elemento, avo, pai, i, i->dir);
        }
    }
}

//verifica se o modelo ja esta na arvore
int existe(char *x){
    NoAN* i = raiz;
    int achou = 0;
    int cmp;

    while(i != NULL && achou == 0){
        cmp = strcmp(x, i->elemento.modelo);

        if(cmp == 0){
            achou = 1;
        }else if(cmp < 0){
            i = i->esq;
        }else{
            i = i->dir;
        }
    }

    return achou;
}

//insere pelo modelo
void inserir(Veiculo elemento){
    if(existe(elemento.modelo) == 0){
        if(raiz == NULL){
            raiz = novoNo(elemento, 0);

        }else if(raiz->esq == NULL && raiz->dir == NULL){
            if(strcmp(elemento.modelo, raiz->elemento.modelo) < 0){
                raiz->esq = novoNo(elemento, 0);
            }else{
                raiz->dir = novoNo(elemento, 0);
            }

        }else if(raiz->esq == NULL){
            if(strcmp(elemento.modelo, raiz->elemento.modelo) < 0){
                raiz->esq = novoNo(elemento, 0);

            }else if(strcmp(elemento.modelo, raiz->dir->elemento.modelo) < 0){
                raiz->esq = novoNo(raiz->elemento, 0);
                raiz->elemento = elemento;

            }else{
                raiz->esq = novoNo(raiz->elemento, 0);
                raiz->elemento = raiz->dir->elemento;
                raiz->dir->elemento = elemento;
            }
            raiz->esq->cor = 0;
            raiz->dir->cor = 0;

        }else if(raiz->dir == NULL){
            if(strcmp(elemento.modelo, raiz->elemento.modelo) > 0){
                raiz->dir = novoNo(elemento, 0);

            }else if(strcmp(elemento.modelo, raiz->esq->elemento.modelo) > 0){
                raiz->dir = novoNo(raiz->elemento, 0);
                raiz->elemento = elemento;

            }else{
                raiz->dir = novoNo(raiz->elemento, 0);
                raiz->elemento = raiz->esq->elemento;
                raiz->esq->elemento = elemento;
            }
            raiz->esq->cor = 0;
            raiz->dir->cor = 0;

        }else{
            inserirRec(elemento, NULL, NULL, NULL, raiz);
        }

        raiz->cor = 0;
    }
}

//pesquisa o modelo mostrando o caminho percorrido
int pesquisarRec(char *x, NoAN* i){
    int resp;
    int cmp;

    if(i == NULL){
        resp = 0;
    }else{
        cmp = strcmp(x, i->elemento.modelo);

        if(cmp == 0){
            resp = 1;
        }else if(cmp < 0){
            printf(" esq");
            resp = pesquisarRec(x, i->esq);
        }else{
            printf(" dir");
            resp = pesquisarRec(x, i->dir);
        }
    }

    return resp;
}

int pesquisar(char *x){
    printf("raiz");
    return pesquisarRec(x, raiz);
}

//mostra em ordem
void caminharCentralRec(NoAN* i){
    char buffer[300];

    if(i != NULL){
        caminharCentralRec(i->esq);
        formatVeiculo(i->elemento, buffer);
        printf("%s\n", buffer);
        caminharCentralRec(i->dir);
    }
}

void caminharCentral(){
    caminharCentralRec(raiz);
}

//libera a memoria da arvore
void liberarRec(NoAN* i){
    if(i != NULL){
        liberarRec(i->esq);
        liberarRec(i->dir);
        free(i);
    }
}

int main(){
    int n;
    Veiculo *veiculos = lerCsv("/tmp/veiculos.csv", &n);

    int id;
    int i;
    int fim = 0;
    char chave[MAX_LINHA];

    start();

    scanf("%d", &id);

    while(id != -1){
        int achou = 0;
        i = 0;

        //busca no csv pelo id
        while(i < n && achou == 0){
            if(veiculos[i].id == id){
                //inserindo na arvore
                inserir(veiculos[i]);
                achou = 1;
            }
            i++;
        }

        scanf("%d", &id);
    }

    fgets(chave, MAX_LINHA, stdin);

    while(fim == 0 && fgets(chave, MAX_LINHA, stdin) != NULL){
        int len = 0;

        while(chave[len] != '\0') len++;
        while(len > 0 && (chave[len - 1] == '\n' || chave[len - 1] == '\r')){
            chave[len - 1] = '\0';
            len--;
        }

        if(strcmp(chave, "FIM") == 0){
            fim = 1;
        }else{
            //pesquisando na arvore
            if(pesquisar(chave)){
                printf(" SIM\n");
            }else{
                printf(" NAO\n");
            }
        }
    }

    //mostrar
    caminharCentral();

    liberarRec(raiz);
    free(veiculos);
    return 0;
}

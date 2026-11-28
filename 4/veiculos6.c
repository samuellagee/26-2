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
typedef struct No {
    Veiculo elemento;
    struct No *esq, *dir;
} No;

No* raiz;

//cria um no com o veiculo
No* novoNo(Veiculo x){
    No* novo = (No*) malloc(sizeof(No));
    novo->elemento = x;
    novo->esq = NULL;
    novo->dir = NULL;
    return novo;
}

//cria a arvore vazia
void start(){
    raiz = NULL;
}

//insere pelo modelo
void inserirRec(Veiculo x, No** i){
    int cmp;

    if(*i == NULL){
        *i = novoNo(x);
    }else{
        cmp = strcmp(x.modelo, (*i)->elemento.modelo);

        if(cmp < 0){
            inserirRec(x, &((*i)->esq));
        }else if(cmp > 0){
            inserirRec(x, &((*i)->dir));
        }
    }
}

void inserir(Veiculo x){
    inserirRec(x, &raiz);
}

//pesquisa o modelo mostrando o caminho percorrido
int pesquisarRec(char *x, No* i){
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
void caminharCentralRec(No* i){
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
void liberarRec(No* i){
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

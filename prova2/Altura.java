import java.util.Scanner;

int altura(){
	return altura(raiz);
}

int altura(No i){
	if(i == null) return -1;
	
	int hEsq = altura(i.esq);
	int hDir = altura(i.dir);

	if(hEsq > hDir) return 1 + hEsq;
	else return 1 + hDir;
}

boolean pesquisa(int elem){
	return pesquisa(elem, raiz);
}

boolean pesquisa(int elem, No i){
	boolean resp = false;
	if(i == null) resp = false;
	else if(elem == i.elem) resp = true;
	else if(elem < i.elem) resp = pesquisa(elem, i.esq);
	else if(elem > i.elem) resp = pesquisa(elem, i.dir);

	return resp;
}

#include <stdlib.h>
#include <stdio.h>

typedef struct Competidor{
	int pon;
	int pro;
	char nome[101];
}Competidor;

void swap(int i, int j, Competidor array[]){
	Competidor tmp = array[i];
	array[i] = array[j];
	array[j] = tmp;
}

int antes(Competidor a, Competidor b){
	if(a.pon > b.pon) return 1;
	if(a.pon < b.pon) return 0;

	if(a.pro > b.pro) return 1;
	if(a.pro < b.pro) return 0;

	return 0; 
}

void ordenar(int esq, int dir, Competidor array[]){
	int i = esq;
	int j = dir;
	Competidor pivo = array[(esq + dir)/2];

	while(i <= j){
		while(antes(array[i], pivo)) i++;
		while(antes(pivo, array[j])) j--;

		if(i <= j){
			swap(i, j, array);
			i++;
			j--;
		}
	}

	if(esq < j) ordenar(esq, j, array);
	if(i < dir) ordenar(i, dir, array);
}

int main(){
	Competidor* array = (Competidor*)malloc(1000*sizeof(Competidor));	

	int n = 0;
	while((scanf("%d %d %[^\n]", &array[n].pon, &array[n].pro, array[n].nome)) != EOF){
		n++;
	}

	ordenar(0, n-1, array);

	for(int i = 0; i < n; i++){
		printf("%d %d %s\n", array[i].pon, array[i].pro, array[i].nome);
	}

	return 0;
}

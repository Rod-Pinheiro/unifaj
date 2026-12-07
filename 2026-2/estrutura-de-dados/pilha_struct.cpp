#include<iostream>
#include<cstdlib>
#include<ctime>
using namespace std;
struct No{
	int dado;//valor armazennado no Nó
	No *prox;//Ponteiro para o próximo Nó
};
//Função para empilhar (push)
void push(No *&topo, int valor){
	No *novo = new No;//Cria um novo nó dinamicamente
	novo -> dado = valor;//Armazena o valor passado como parâmetro no Nó
	novo -> prox = topo;//Faz o novo apontar p/ o proximo no
	topo = novo;//Atualiza o topo da pilha
	cout<<"Elemento "<<valor<<" Empilhado"<<endl;
}
//Função desempilhar (pop)
int pop(No *&topo){
	if(topo==nullptr){//bloodshed dev c++ NULL
		cout<<"Pilha vazia "<<endl;
		return -1;
	}
	No *temp = topo;
	int valor = topo->dado;
	topo = topo->prox;
	delete temp;
	cout<<"Elemento "<<valor<<" Desempilhado "<<endl;
	return valor;
}
//Função para acessar o elemento do topo
int top(No *topo){
	if(topo==nullptr){//bloodshed dev c++ NULL
		cout<<"Pilha vazia "<<endl;
		return -1;
	}
	return topo -> dado;//retorna o valor armazenado no topo
}
//Verifica se a pilha está vazia
bool empty(No *topo){
	return topo == nullptr;
}
//Exibir os elementos da pilha
void exibir(No *topo){
	if(topo==nullptr){//bloodshed dev c++ NULL
		cout<<"Pilha vazia "<<endl;
		return;
	}
	cout<<"Elementos da pilha (Topo - Base) ";
	No *atual = topo;
	while(atual != nullptr){
		cout<<atual -> dado<<" ";
		atual = atual -> prox;
	}
	cout<<endl;
}
int main(){
	No *pilha = nullptr;
	int valor;
	srand(time(NULL));
	for(int i=1;i<=5;i++){
		valor = rand()%10;
		push(pilha,valor);
	}
	exibir(pilha);
	cout<<(empty(pilha)? "A pilha esta vazia":"A pilha NAO esta vazia")<<endl;
	pop(pilha);
	while(!empty(pilha)){
		pop(pilha);
	}
	cout<<(empty(pilha)? "A pilha esta vazia":"A pilha NAO esta vazia")<<endl;
	return 0;


}
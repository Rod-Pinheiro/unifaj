#include <iostream>
using namespace std;

int maior_vet(int v[],int dim){
	int maior;
	if (dim==1)
		return v[0];
	else
	{
		maior = maior_vet(v,dim-1);
		if(maior > v[dim-1])
			return maior;
		else
			return v[dim-1];
	}	
}
int main(){
	int max, v[5]={8,1,3,14,2};
	max = maior_vet(v,5);
	cout<<"Maior Valor = "<<max;
}
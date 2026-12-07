#include <iostream>
using namespace std;

float potencia(float x, int n)
{ 
	if(n==0)	/* Caso base */
		return 1.0;	
	else
		return x*potencia(x, n-1); /*Chamada recursiva*/
}
int main(){
	
	cout<<potencia(2,4);
}
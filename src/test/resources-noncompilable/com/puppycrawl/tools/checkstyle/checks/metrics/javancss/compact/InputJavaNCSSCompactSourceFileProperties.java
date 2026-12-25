/*
JavaNCSS
methodMaximum = 2
classMaximum = 3
fileMaximum = 4
recordMaximum = 1


*/

// non-compiled with javac: Compilable with Java25

int a = 1;
// 2 violations above:
//  'NCSS for this class is 10 (max allowed is 3).'
//  'NCSS for this file is 10 (max allowed is 4).'
int b = 2;

void main() {
}

int compute() { // violation 'NCSS for this method is 4'
    int x = 1;
    int y = 2;
    return x + y;
}

record Point(int x, int y) { // violation 'NCSS for this record is 3'
    Point {
        System.out.println(x);
    }
}

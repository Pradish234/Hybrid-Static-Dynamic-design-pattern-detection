package templatemethodpatterns9;

abstract class Compiler {
    public final void compileProgram() {
        parseSource();
        optimizeCode();
        generateBinary();
    }

    protected abstract void parseSource();
    protected abstract void optimizeCode();
    protected abstract void generateBinary();
}

class JavaCompiler extends Compiler {
    @Override
    protected void parseSource() {
        System.out.println("Parsing Java source code.");
    }

    @Override
    protected void optimizeCode() {
        System.out.println("Applying Java bytecode optimizations.");
    }

    @Override
    protected void generateBinary() {
        System.out.println("Generating JVM bytecode (.class files).");
    }
}

class CCompiler extends Compiler {
    @Override
    protected void parseSource() {
        System.out.println("Parsing C source code.");
    }

    @Override
    protected void optimizeCode() {
        System.out.println("Applying C-level optimizations.");
    }

    @Override
    protected void generateBinary() {
        System.out.println("Generating native machine code binary.");
    }
}

public class TemplateDemo9 {
    public static void main(String[] args) {
        Compiler java = new JavaCompiler();
        java.compileProgram();

        Compiler c = new CCompiler();
        c.compileProgram();
    }
}

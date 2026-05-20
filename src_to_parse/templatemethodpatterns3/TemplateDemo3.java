package templatemethodpatterns3;

abstract class ReportGenerator {
    public final void generate() {
        loadData();
        format();
        export();
    }

    protected abstract void loadData();
    protected abstract void format();
    protected abstract void export();
}

class PdfReport extends ReportGenerator {
    @Override
    protected void loadData() {
        System.out.println("Loading data for PDF Report");
    }

    @Override
    protected void format() {
        System.out.println("Formatting PDF layout");
    }

    @Override
    protected void export() {
        System.out.println("Exporting as PDF");
    }
}

class ExcelReport extends ReportGenerator {
    @Override
    protected void loadData() {
        System.out.println("Loading data for Excel Report");
    }

    @Override
    protected void format() {
        System.out.println("Applying Excel formatting");
    }

    @Override
    protected void export() {
        System.out.println("Exporting as Excel File");
    }
}

public class TemplateDemo3 {
    public static void main(String[] args) {
        ReportGenerator pdf = new PdfReport();
        pdf.generate();

        ReportGenerator excel = new ExcelReport();
        excel.generate();
    }
}

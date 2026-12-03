import csv.CSVReader;
import csv.CSVWriter;

void main() {
    // todo
    CSVReader csvReader = new CSVReader();
    try {
        List<String[]> data = csvReader.readCSV("src/data/roster.csv", true);
        for (int i = 0; i < data.size(); i++) {
            System.out.println(Arrays.toString(data.get(i)));
        }

        CSVWriter writer = new CSVWriter();
        writer.writeCSV("src/data/exported_roster.csv", data);

        String[] header = {"student_name", "student_id", "email"};
        writer.writeCSV("src/data/exported_roster_header.csv", data, header);
    } catch (IOException e) {
        e.printStackTrace();
        System.exit(1);
    }
}

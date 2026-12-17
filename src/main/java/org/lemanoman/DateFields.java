package org.lemanoman;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/** Date spinners that read and write java.time values. */
final class DateFields {

    private DateFields() {
    }

    static JSpinner create(String pattern, LocalDateTime value) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, pattern);
        editor.getFormat().setLenient(false); // reject dates such as 31 February
        spinner.setEditor(editor);
        write(spinner, value);
        return spinner;
    }

    static LocalDateTime read(JSpinner spinner) {
        return LocalDateTime.ofInstant(((Date) spinner.getValue()).toInstant(), ZoneId.systemDefault());
    }

    static void write(JSpinner spinner, LocalDateTime value) {
        spinner.setValue(Date.from(value.atZone(ZoneId.systemDefault()).toInstant()));
    }
}

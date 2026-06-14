package com.upiiz.plantillas.services;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.upiiz.plantillas.entities.Aspirante;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera la constancia del aspirante en formato PDF (pagina 4-e) con OpenPDF,
 * replicando el formato de la "Constancia" de la Unidad de Educacion Continua del IPN.
 */
@Service
public class ConstanciaPdfService {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "MX"));

    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color());
    private static final Font SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 11);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

    private static java.awt.Color Color() {
        return java.awt.Color.BLACK;
    }

    public byte[] generar(Aspirante aspirante) {
        Document documento = new Document(PageSize.LETTER, 70, 70, 60, 60);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(documento, out);
            documento.open();

            // Encabezado institucional
            Paragraph encabezado = new Paragraph();
            encabezado.add(new Chunk("Instituto Politecnico Nacional\n", TITULO));
            encabezado.add(new Chunk("Unidad de Educacion Continua", TITULO));
            encabezado.setAlignment(Element.ALIGN_CENTER);
            encabezado.setSpacingAfter(28f);
            documento.add(encabezado);

            documento.add(linea("CONSTANCIA", SUBTITULO, Element.ALIGN_LEFT, 0f));
            documento.add(linea("A QUIEN CORRESPONDA:", SUBTITULO, Element.ALIGN_LEFT, 22f));

            documento.add(linea("Por medio de la presente se hace constar que:", NORMAL, Element.ALIGN_LEFT, 16f));

            Paragraph nombre = new Paragraph(aspirante.getNombre().toUpperCase(), NEGRITA);
            nombre.setSpacingAfter(16f);
            documento.add(nombre);

            String matricula = aspirante.getMatricula() != null ? aspirante.getMatricula() : "N/D";
            Paragraph p1 = new Paragraph();
            p1.add(new Chunk("con numero de matricula ", NORMAL));
            p1.add(new Chunk(matricula, NEGRITA));
            p1.add(new Chunk(", se encuentra inscrito en el Curso de Preparacion para el Ingreso al "
                    + "Nivel Superior del Instituto Politecnico Nacional (IPN).", NORMAL));
            p1.setAlignment(Element.ALIGN_JUSTIFIED);
            p1.setSpacingAfter(14f);
            documento.add(p1);

            Paragraph p2 = new Paragraph("El curso tiene como objetivo brindar a los alumnos las herramientas y "
                    + "conocimientos necesarios para enfrentar con exito el examen de admision al nivel superior de "
                    + "nuestra institucion. La duracion del curso es de 4 meses y se desarrolla en las instalaciones de "
                    + "la Unidad Profesional Interdisciplinaria de Ingenieria campus Zacatecas (UPIIZ-IPN).", NORMAL);
            p2.setAlignment(Element.ALIGN_JUSTIFIED);
            p2.setSpacingAfter(14f);
            documento.add(p2);

            Paragraph p3 = new Paragraph("La fecha de inicio del curso fue el 02 de febrero de 2026 y la fecha de "
                    + "finalizacion prevista es el 12 de junio de 2026.", NORMAL);
            p3.setAlignment(Element.ALIGN_JUSTIFIED);
            p3.setSpacingAfter(14f);
            documento.add(p3);

            Paragraph p4 = new Paragraph("Para cualquier informacion adicional, favor de comunicarse a nuestras "
                    + "oficinas o al telefono (492) 123 4567.", NORMAL);
            p4.setAlignment(Element.ALIGN_JUSTIFIED);
            p4.setSpacingAfter(26f);
            documento.add(p4);

            documento.add(linea("Sin mas por el momento, quedo a sus ordenes.", NORMAL, Element.ALIGN_LEFT, 26f));
            documento.add(linea("Atentamente,", NEGRITA, Element.ALIGN_LEFT, 48f));

            documento.add(linea("Ing. Coordinador del Curso", NEGRITA, Element.ALIGN_LEFT, 0f));
            documento.add(linea("Director/Coordinador del Curso", NORMAL, Element.ALIGN_LEFT, 0f));
            documento.add(linea("Unidad de Educacion Continua", NORMAL, Element.ALIGN_LEFT, 0f));
            documento.add(linea("Instituto Politecnico Nacional", NORMAL, Element.ALIGN_LEFT, 18f));
            documento.add(linea("Zacatecas, Zac., a " + LocalDate.now().format(FECHA) + ".", NORMAL,
                    Element.ALIGN_LEFT, 0f));

            documento.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new RuntimeException("No se pudo generar la constancia PDF", e);
        }
    }

    private Paragraph linea(String texto, Font font, int alineacion, float spacingAfter) {
        Paragraph p = new Paragraph(texto, font);
        p.setAlignment(alineacion);
        p.setSpacingAfter(spacingAfter);
        return p;
    }
}

// This software is released into the Public Domain.  See copying.txt for details.
package org.openstreetmap.osmosis.kakasi;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openstreetmap.osmosis.core.Osmosis;
import org.openstreetmap.osmosis.testutil.AbstractDataTest;


public class KakasiPluginTest extends AbstractDataTest {
    private static final Charset EUC_JP = Charset.forName("EUCJP");

    @Before
    public void setUp() {
        File largeDictionary = dataUtils.createDataFile("../../dict/SKK-JISYO.L", EUC_JP);
        assertNotNull(largeDictionary);
        assertTrue(largeDictionary.exists());

        File geoDictionary = dataUtils.createDataFile("../../dict/SKK-JISYO.geo", EUC_JP);
        assertNotNull(geoDictionary);
        assertTrue(geoDictionary.exists());

        File stationDictionary = dataUtils.createDataFile("../../dict/SKK-JISYO.station", EUC_JP);
        assertNotNull(stationDictionary);
        assertTrue(stationDictionary.exists());

        File propperNounDictionary = dataUtils.createDataFile("../../dict/SKK-JISYO.propernoun", EUC_JP);
        assertNotNull(propperNounDictionary);
        assertTrue(propperNounDictionary.exists());

        dataUtils.addToken("%DICT_LARGE%", largeDictionary.getAbsolutePath());
        dataUtils.addToken("%DICT_STATION%", stationDictionary.getAbsolutePath());
        dataUtils.addToken("%DICT_GEO%", geoDictionary.getAbsolutePath());
        dataUtils.addToken("%DICT_PROPERNOUN%", propperNounDictionary.getAbsolutePath());
    }


    @After
    public void tareDown() {
        dataUtils.clearTokens();
    }


    @Test
    public void testHospitalNode() throws IOException {
        File sourceFile = dataUtils.createDataFile("v0_6/hospital/385218500.xml");
        File expectedFile = dataUtils.createDataFile("v0_6/hospital/385218500-expected.xml");
        File outputFile = dataUtils.newFile();

        File configFile = dataUtils.createDataFile("v0_6/standard-user-config.xml");

        // @formatter:off
        Osmosis.run(new String[] {
            "-q",
            "--read-xml-0.6",
            sourceFile.getPath(),
            "--kakasi-0.6",
            "file=" + configFile,
            "--tag-sort-0.6",
            "--write-xml-0.6", outputFile.getPath() });
        // @formatter:on

        dataUtils.compareFiles(outputFile, expectedFile);
    }


    /**
     * Tests a cafe in the Tokushima region with a dot in its name.
     *
     * @see N34° 03.054 E134° 33.034
     * @throws IOException
     */
    @Test
    public void testCafeNode() throws IOException {
        File sourceFile = dataUtils.createDataFile("v0_6/cafe/226504231.xml");
        File expectedFile = dataUtils.createDataFile("v0_6/cafe/226504231-expected.xml");
        File outputFile = dataUtils.newFile();

        File configFile = dataUtils.createDataFile("v0_6/standard-user-config.xml");

        // @formatter:off
        Osmosis.run(new String[] {
            "-q",
            "--read-xml-0.6",
            sourceFile.getPath(),
            "--kakasi-0.6",
            "file=" + configFile,
            "--tag-sort-0.6",
            "--write-xml-0.6", outputFile.getPath() });
        // @formatter:on

        dataUtils.compareFiles(outputFile, expectedFile);
    }


    /**
     * Tests a hotel in the Tokushima region with two dots in its name.
     *
     * @see N34° 04.012 E134° 32.861
     * @throws IOException
     */
    @Test
    public void testHotelNode() throws IOException {
        File sourceFile = dataUtils.createDataFile("v0_6/hotel/310173328.xml");
        File expectedFile = dataUtils.createDataFile("v0_6/hotel/310173328-expected.xml");
        File outputFile = dataUtils.newFile();

        File configFile = dataUtils.createDataFile("v0_6/standard-user-config.xml");

        // @formatter:off
        Osmosis.run(new String[] {
            "-q",
            "--read-xml-0.6",
            sourceFile.getPath(),
            "--kakasi-0.6",
            "file=" + configFile,
            "--tag-sort-0.6",
            "--write-xml-0.6", outputFile.getPath() });
        // @formatter:on

        dataUtils.compareFiles(outputFile, expectedFile);
    }


    /**
     * Tests a post office in the Tokushima region with address processing as
     * well.
     *
     * @see 34.0675660, 134.5478650
     * @throws IOException
     */
    @Test
    public void testPostOfficeNode() throws IOException {
        File sourceFile = dataUtils.createDataFile("v0_6/post-office/1423657675.xml");
        File expectedFile = dataUtils.createDataFile("v0_6/post-office/1423657675-expected.xml");
        File outputFile = dataUtils.newFile();

        File configFile = dataUtils.createDataFile("v0_6/standard-user-config.xml");
        File addressConfigFile = dataUtils.createDataFile("v0_6/address-user-config.xml");

        // @formatter:off
        Osmosis.run(new String[] {
            "-q",
            "--read-xml-0.6",
            sourceFile.getPath(),
            "--kakasi-0.6",
            "file=" + configFile,
            "--kakasi-0.6",
            "file=" + addressConfigFile,
            "--tag-sort-0.6",
            "--write-xml-0.6", outputFile.getPath() });
        // @formatter:on

        dataUtils.compareFiles(outputFile, expectedFile);
    }
}

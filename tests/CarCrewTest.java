package com.g11k.corrida.car;

import com.g11k.corrida.testkit.Check;

public class CarCrewTest {
    public static void main(String[] args) {
        Check c = new Check("CarCrewTest");
        c.ok(WhoDrives.PAI.crew().driver() == Driver.DAD && WhoDrives.PAI.crew().riders.get(1) == Driver.SON, "PAI: dad on the left");
        c.ok(WhoDrives.FILHO.crew().driver() == Driver.SON && WhoDrives.FILHO.crew().riders.get(1) == Driver.DAD, "FILHO: the son on the left");
        c.ok(WhoDrives.JUNTOS.crew().driver() == Driver.DAD && WhoDrives.JUNTOS.sonReadsAloud(), "JUNTOS: dad steers, the son reads");
        c.ok(!WhoDrives.PAI.sonReadsAloud() && !WhoDrives.FILHO.sonReadsAloud(), "only JUNTOS reads aloud");
        c.ok(Crew.of(WhoDrives.FILHO).riders.size() == 2, "both are always in the cabin");
        c.ok(WhoDrives.PAI.next() == WhoDrives.FILHO && WhoDrives.FILHO.next() == WhoDrives.JUNTOS && WhoDrives.JUNTOS.next() == WhoDrives.PAI,
                "the garage button cycles");
        c.ok(WhoDrives.byName("FILHO") == WhoDrives.FILHO && WhoDrives.byName("x") == WhoDrives.PAI && WhoDrives.byName(null) == WhoDrives.PAI,
                "saved names load, unknown ones mean PAI");
        c.ok(Driver.DAD.hair != Driver.SON.hair, "dad has dark hair, the son brown");
        c.finish();
    }
}

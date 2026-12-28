package com.dwelguisz.year2026;

import com.dwelguisz.base.AoCDay;
import com.dwelguisz.base.AoCYear;

public class AoCYear2026 extends AoCYear {
    AoCDay AOC_DAYS[] = { new DustyShed(), new FulminatingFarmland(), new FoggyForest(),
        new PerilousPier(), new RhythmicFactory(), new ObscuredAirfield(),
            new LavaFlow(), new WordPass(), new PeacefulParlor(), new IcyExpanse(),
            new SprawlingWarehouse(), new UnfathomableWorkshop()
    };

    public AoCYear2026(int year) { super(year); }

    @Override
    public void runOneDay(int day) {
        runOneDay(year, day, true);
    }

    @Override
    protected int numberOfDays() {
        return AOC_DAYS.length;
    }

    @Override
    public void runOneDay(int year, int day, boolean printStatements) {
        AoCDay aoCDay = AOC_DAYS[day-1];
        aoCDay.run(printStatements, year, day);
    }

    @Override
    public void getSummary(int day) {
        AOC_DAYS[day-1].printSummary(day);
    }

}

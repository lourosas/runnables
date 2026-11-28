//////////////////////////////////////////////////////////////////////
/*
Copyright 2024 Lou Rosas

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program. If not, see <http://www.gnu.org/licenses/>.
*/
package rosas.lou.runnables;

import java.lang.*;
import java.util.*;
import rosas.lou.runnables.*;

public class GenericStageData extends StageData{
   ////////////////////////////Constructor////////////////////////////
   //
   //
   //
   GenericStageData
   (
      double           dryWeight,
      double           dryMass,
      String           error,
      long             model,
      boolean          isError,
      int              number,
      int              engines,
      double           loadedMass,
      double           maxWeight,
      double           tolerance,
      double           weight, //Calculated Weight
      List<EngineData> engineData,
      FuelSystemData   fuelSystemData
   ){
      this.dryWeight(dryWeight);
      this.dryMass(dryMass);
      this.error(error);
      this.model(model);
      this.isError(isError);
      this.stageNumber(number);
      this.engines(engines);
      this.loadedMass(loadedMass);
      this.maxWeight(maxWeight);
      this.tolerance(tolerance);
      this.weight(weight);
      this.engineData(engineData);
      this.fuelSystemData(fuelSystemData);
      this.errors();
   }
}
//////////////////////////////////////////////////////////////////////

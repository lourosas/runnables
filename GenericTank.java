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

import java.util.*;
import java.io.*;
import rosas.lou.runnables.*;

public class GenericTank extends Tank implements Runnable{
   private boolean _kill;
   private Thread  _rt0;

   {
      _kill  = false;
      _rt0   = null;

      stage  = -1;
      number = -1;
      obj    = null;

      lowerLimitCapacity = Double.NaN;
      upperLimitCapacity = Double.NaN;
      lowerLimitTemp     = Double.NaN;
      upperLimitTemp     = Double.NaN;
      lowerLimitER       = Double.NaN;
      upperLimitER       = Double.NaN;
   };

   ///////////////////////////Constructor/////////////////////////////
   //
   //
   //
   public GenericTank(int stg, int num){
      if(stg > 0){
         this.stage  = stg;
      }
      if(num > 0){
         this.number = num;
      }
      this.obj = new Object();
      this.setUpThread();
   }

   ////////////////////////////Private Methods////////////////////////
   //
   //
   //
   private void setUpThread(){
      String name = new String("Tank: "+this.stage+", ");
      name += this.number;
      this._rt0 = new Thread(this, name);
      this._rt0.start();
   }
   ///////////////////////////Tank Overrides//////////////////////////

   //////////////////////////Runnble Interface////////////////////////
   //
   //
   //
   public void run(){
      try{
         boolean check   = false;
         int     compare = -1;
         int     counter = 0;
         while(true){
            if(this._kill){
               throw new InterruptedException();
            }
            if(this.getStateSubstate() != null){
               if(this.getStateSubstate().state() == INIT){
                  //For Initialize, check every 5 seconds...
                  compare = 5000;
               }
               if((compare > 0) && (counter++%compare == 0)){
                  check   = true;
                  counter = 1;
               }
            }
            if(check){
               this.monitorTank();
               this.checkErrors();
               this.alertSubscribers();
               check = false;
            }
            Thread.sleep(1);
         }
      }
      catch(InterruptedException ie){}
      catch(NullPointerException npe){
         npe.printStackTrace();
         System.exit(0);
      }
   }
}
//////////////////////////////////////////////////////////////////////

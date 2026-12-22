//////////////////////////////////////////////////////////////////////
/*
Copyright 2026 Lou Rosas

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
import java.io.*;
import rosas.lou.runnables.*;
import rosas.lou.clock.*;

public class GenericLaunchMechanism extends LaunchMechanism
implements Runnable{
   private static boolean TOPRINT = true;
   private boolean             _kill;
   private Thread              _rt0;
   private boolean             _start;

   {
      _kill               = false;
      _rt0                = null;
      _start              = false;
      holdNumber          = -1;
      obj                 = null;
      rocket              = null;
      lowerLimitWeight    = Double.NaN;
      upperLimitWeight    = Double.NaN;
      lowerLimitTension   = Double.NaN;
      upperLimitTension   = Double.NaN;
      lowerLimitAngle     = Double.NaN;
      upperLimitAngle     = Double.NaN;
   };

   ////////////////////////////Constructors///////////////////////////
   //
   //
   //
   public GenericLaunchMechanism(int hold){
      this.obj = new Object();
      if(hold > -1){
         this.holdNumber = hold;
         //Test Prints
         System.out.println("Generic Launch Mechanism "+this.holdNumber);
      }
      this.setUpThread();
   }

   //////////////////////////Private Methods//////////////////////////
   //
   //
   //
   public void setUpThread(){
      String name = new String("Generic Launch Mechanism");
      this._rt0   = new Thread(this, name);
      this._rt0.start();
   }

   //////////////////////Launch Mechanism Overrides///////////////////

   /////////////////Runnable Interface Implementation/////////////////
   //
   //
   //
   public void run(){
      try{
         int     count = 1;
         boolean check = false;
         while(true){
            if(this._kill){
               throw new InterruptedException();
            }
            if(this.getStateSubstate() != null){
               if(this.getStateSubstate().state() == INIT){
                  if(count++%12000 == 0){
                     check = true;
                     count = 1; //Reset the counter
                  }
               }
               if(check){
                  /* Temporary
                  this.monitorMechanism();
                  this.checkErrors();
                  this.alertSubscribers();
                  */
                  check = false;
               }
            }
            Thread.sleep(1);
         }
      }
      catch(InterruptedException  ie){}
      catch(NullPointerException npe){
         npe.printStackTrace();
         System.exit(0);
      }
   }
}
//////////////////////////////////////////////////////////////////////

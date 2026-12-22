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
public class GenericLaunchPlatform extends LaunchPlatform 
implements Runnable{
   private static boolean TOPRINT = true;
   private boolean             _kill;
   private Thread              _rt0;
   private boolean             _start;

   {
      _kill      = false;
      _rt0       = null;
      _start     = false;
      mechanisms = null;
      obj        = null;
      rocket     = null;
   };

   ////////////////////////////Constructors///////////////////////////
   //
   //
   //
   public GenericLaunchPlatform(){
      this.obj = new Object();
      this.setUpThread();
   }

   //////////////////////////Private Methods//////////////////////////
   //
   //
   //
   private void setUpThread(){
      String name = new String("Generic Launch Platform");
      this._rt0   = new Thread(this, name);
      this._rt0.start();
   }

   //////////////////////Launch Platform Overrides////////////////////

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
                  //In the Initialization State, check every
                  //12 seconds
                  if(count++%12000 == 0){
                     check = true;
                     count = 1; //Reset the counter
                  }
               }
               if(check){
                  check = false;
                  this.monitorPlatform();
                  this.checkErrors();
                  this.alertSubscribers();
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

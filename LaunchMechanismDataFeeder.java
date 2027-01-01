//////////////////////////////////////////////////////////////////////
/*
Copyright 2025 Lou Rosas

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
import java.text.*;
import java.time.*;
import java.time.format.*;
import rosas.lou.runnables.*;
import rosas.lou.clock.*;

public class LaunchMechanismDataFeeder implements DataFeeder,
Runnable{
   private LaunchStateSubstate.State INIT             = null;
   private LaunchStateSubstate.State PREL             = null;
   private LaunchStateSubstate.State IGNI             = null;
   private LaunchStateSubstate.State LAUN             = null;
   private LaunchStateSubstate.State ASCE             = null;
   private LaunchStateSubstate.PreLaunchSubstate SET  = null;
   private LaunchStateSubstate.PreLaunchSubstate CONT = null;
   private LaunchStateSubstate.PreLaunchSubstate FUEL = null;
   private LaunchStateSubstate.PreLaunchSubstate HOLD = null;
   private LaunchStateSubstate.IgnitionSubstate  IGN  = null;
   private LaunchStateSubstate.IgnitionSubstate  BUP  = null;
   private LaunchStateSubstate.AscentSubstate    STG  = null;
   private LaunchStateSubstate.AscentSubstate    IGNE = null; 


   private Initializable           _initializable;
   private LaunchMechanismData     _calcLaunchMechanismData;
   private LaunchStateSubstate     _stateSubstate;
   private Object                  _obj;  //Threading
   private Rocket                  _rocket;
   private Thread                  _t0;
   
   private int                     _timerCompare;
   private double                  _lowerLimitAngle;
   private double                  _upperLimitAngle;
   private double                  _lowerLimitTension;
   private double                  _upperLimitTension;
   private double                  _lowerLimitWeight;
   private double                  _upperLimitWeight;

   private int                     _number;

   {
      INIT = LaunchStateSubstate.State.INITIALIZE;
      PREL = LaunchStateSubstate.State.PRELAUNCH;
      IGNI = LaunchStateSubstate.State.IGNITION;
      LAUN = LaunchStateSubstate.State.LAUNCH;
      ASCE = LaunchStateSubstate.State.ASCENT;
      SET  = LaunchStateSubstate.PreLaunchSubstate.SET;
      CONT = LaunchStateSubstate.PreLaunchSubstate.CONTINUE;
      FUEL = LaunchStateSubstate.PreLaunchSubstate.FUELING;
      HOLD = LaunchStateSubstate.PreLaunchSubstate.HOLD;
      IGN  = LaunchStateSubstate.IgnitionSubstate.IGNITION;
      BUP  = LaunchStateSubstate.IgnitionSubstate.BUILDUP;
      STG  = LaunchStateSubstate.AscentSubstate.STAGING;
      IGNE = LaunchStateSubstate.AscentSubstate.IGNITEENGINES;

      _initializable           = null;
      _calcLaunchMechanismData = null;
      _stateSubstate           = null;
      _obj                     = null;
      _rocket                  = null;
      _t0                      = null;

      _timerCompare            = -1;
      _lowerLimitAngle         = Double.NaN;
      _upperLimitAngle         = Double.NaN;
      _lowerLimitTension       = Double.NaN;
      _upperLimitTension       = Double.NaN;
      _lowerLimitWeight        = Double.NaN;
      _upperLimitWeight        = Double.NaN;
      _number                  = -1;
   };

   ///////////////////////////Constructors////////////////////////////
   //
   //
   //
   public LaunchMechanismDataFeeder(int number, Rocket rckt){
      this.setUpNumber(number);
      this.setUpRocket(rckt);
      this.setUpThread();
      this.setLimits();
   }

   ///////////////////////////Public Methods//////////////////////////

   //////////////////////////Private Methods//////////////////////////
   ///
   ///
   ///
   private double setHoldAngle(){
      double angle  = Double.NaN;
      double ll     = this._lowerLimitAngle;
      double ul     = this._upperLimitAngle;
      boolean found = false;
      Random random = new Random();
      int    seed   = 90;//Between 0 and 90 Degrees
      while(!found){
         angle = random.nextInt(seed) + random.nextDouble();
         if(angle >= ll && angle <= ul){
            found = true;
         }
      }
      return angle;
   }

   ///
   ///
   ///
   private void setLimits(){
      double angle             = Double.NaN;
      double tol               = Double.NaN;
      double weight            = Double.NaN;
      double tension           = Double.NaN;
      LaunchMechanismData data = null;
      RocketData rdata         = null;
      if(this._stateSubstate != null){
         try{
            LaunchMechanismData d = null;
            d =(LaunchMechanismData)this._initializable.initialized();
            data = d;
            //If _rocket is null, will throw an Exception
            rdata = (RocketData)this._rocket.initializationStatus();
            if(this._stateSubstate.state() == INIT){
               weight = rdata.emptyWeight();
            }
         }
         catch(ClassCastException cce){
            cce.printStackTrace();
            System.exit(1);
         }
         catch(NullPointerException npe){
            rdata  = null;
            weight = 0;
         }
         if(this._stateSubstate.state() == INIT){
            //In INIT, set the data every 10 seconds
            this._timerCompare = 10000;
         }
         angle                   = data.angle();
         tol                     = data.tolerance();
         this._lowerLimitAngle   = tol*angle;
         this._upperLimitAngle   = (2-tol)*angle;
         tension = weight/Math.sin(Math.toRadians(angle));
         this._lowerLimitWeight  = tol*weight; 
         this._upperLimitWeight  = (weight==0)?0.001:(2-tol)*weight;
         this._lowerLimitTension = tol*tension;
         this._upperLimitTension = (tension==0)?0.001:(2-tol)*tension;
      }
   }

   //Weight, Hold Andle, Tension
   //
   //
   private void setMeasuredData(double w, double ha, double ten){
      LaunchMechanismData ld = null;
      try{
         ld = (LaunchMechanismData)this._initializable.initialized();
         int hds    = ld.holds();
         int num    = this._number;
         double tol = ld.tolerance();
         LaunchMechanismData lmd = null;
         lmd = new GenericLaunchMechanismData(ha,//Hold Angle
                                              null, //Error
                                              false,//Is Error
                                              hds,  //Holds
                                              w,    //Measured Weight
                                              num,  //Number
                                              ten,  //Tension
                                              tol); //Tolerance
         synchronized(this._obj){
            this._calcLaunchMechanismData = lmd;
System.out.println("<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<");
System.out.println("FUCK");
System.out.println(this._calcLaunchMechanismData);
System.out.println("<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<");
         }
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
   }

   //
   //
   //
   private double setTension(double weight, double angle){
      boolean found  = false;
      double holds   = Double.NaN;
      double tension = Double.NaN;
      try{
         LaunchMechanismData lmd = null;
         lmd = (LaunchMechanismData)this._initializable.initialized();
         holds = (double)lmd.holds();
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      double ll = this._lowerLimitTension/holds;
      double ul = this._upperLimitTension/holds;
      while(!found){
         tension = (weight/Math.sin(Math.toRadians(angle)));
         if(tension >= ll && tension <= ul){
            found = true;
         }
      }
      return tension;
   }

   ///
   ///
   ///
   private void setUpNumber(int armNumber){
      //Just to try something new...
      this._number = armNumber < 0 ? -1 : armNumber;
   }

   //
   //
   //
   private void setUpRocket(Rocket rckt){
      if(rckt != null){
         this._rocket = rckt;
      }
   }

   ///
   ///
   ///
   private void setUpThread(){
      this._obj = new Object();
      this._t0  = new Thread(this);
      this._t0.start();
   }

   //
   //
   //
   private double setWeight(){
      double weight = Double.NaN;    
      double ll     = this._lowerLimitWeight;
      double ul     = this._upperLimitWeight;
      boolean found = false;
      Random random = new Random();
      while(!found){
         //Check to see if the Rocket is loaded
         //MUST DIVIDE THE LIMITS by the number of holds!!!
         RocketData rdata = null;
         double tempWeight = Double.NaN;
         try{
            rdata = (RocketData)this._rocket.monitor();
            tempWeight = rdata.calculatedWeight();
            synchronized(this._obj){
               weight=tempWeight+(random.nextDouble())*tempWeight;
            }
         }
         catch(NullPointerException npe){
            try{
               rdata=(RocketData)this._rocket.initializationStatus();
               tempWeight = rdata.emptyWeight();
            }
            catch(NullPointerException npe2){
               tempWeight = ll;
            }
            synchronized(this._obj){
               weight = tempWeight + (random.nextDouble());
            }
         }
         if(weight >= ll && weight <= ul){
            found = true;
         }
      }
      try{
         LaunchMechanismData lmd = null;
         lmd = (LaunchMechanismData)this._initializable.initialized();
         double holds = (double)lmd.holds();
         synchronized(this._obj){
            weight /= holds;
         }
      }
      catch(ClassCastException cce){
         System.out.println(cce);
         System.exit(1);
      }
      synchronized(this._obj){
         return weight;
      }
   }

   ////////////////DataFeeder Interface Implementation////////////////
   ///
   ///
   ///
   public void addInitializable(Initializable init){
      if(init != null){
         this._initializable = init;
      }
   }

   //
   //
   //
   public Object monitor(){
      //Check Weight
      //Check Arm Tension
      //Check Hold Angle
      return null;
   }

   //
   //
   //
   public void setStateSubstate(LaunchStateSubstate state){
      if(state != null){
         this._stateSubstate = state;
         this.setLimits();
      }
   }
   
   /////////////////Runnable Interface Implementation/////////////////
   ///
   ///
   ///
   public void run(){
      boolean check   = false;
      int     counter = 0;
      try{
         while(true){
            int compare = this._timerCompare;
            if((compare > 0) && (counter++%compare == 0)){
               check   = true;
               counter = 1;
            }
            if(check){
               //Check Weight
               double w = this.setWeight();
               //Check Hold Angle
               double ha = this.setHoldAngle();
               //Check Arm Tension
               double ten = this.setTension(w, ha);
               this.setMeasuredData(w,ha,ten);
               check = false;
            }
            Thread.sleep(1);
         }
      }
      catch(InterruptedException ie){}
   }
}

//////////////////////////////////////////////////////////////////////

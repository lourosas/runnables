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
   }

   ///////////////////////////Public Methods//////////////////////////

   //////////////////////////Private Methods//////////////////////////
   ///
   ///
   ///
   private void setLimits(){}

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
      }
   }
   
   /////////////////Runnable Interface Implementation/////////////////
   ///
   ///
   ///
   public void run(){
      boolean check   = false;
      int     counter = 0;
      int     compare = -1;
      try{
         while(true){
            this.setLimits();
            Thread.sleep(1);
         }
      }
      catch(InterruptedException ie){}
   }
}

//////////////////////////////////////////////////////////////////////

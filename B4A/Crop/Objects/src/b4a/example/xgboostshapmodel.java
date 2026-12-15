package b4a.example;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.B4AClass;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.debug.*;

public class xgboostshapmodel extends B4AClass.ImplB4AClass implements BA.SubDelegator{
    private static java.util.HashMap<String, java.lang.reflect.Method> htSubs;
    private void innerInitialize(BA _ba) throws Exception {
        if (ba == null) {
            ba = new BA(_ba, this, htSubs, "b4a.example.xgboostshapmodel");
            if (htSubs == null) {
                ba.loadHtSubs(this.getClass());
                htSubs = ba.htSubs;
            }
            
        }
        if (BA.isShellModeRuntimeCheck(ba)) 
			   this.getClass().getMethod("_class_globals", b4a.example.xgboostshapmodel.class).invoke(this, new Object[] {null});
        else
            ba.raiseEvent2(null, true, "class_globals", false);
    }

 public anywheresoftware.b4a.keywords.Common __c = null;
public int _num_trees = 0;
public int _num_nodes = 0;
public int _num_features = 0;
public int _num_classes = 0;
public int _num_masks = 0;
public double _base_score = 0;
public int[] _treestart = null;
public int[] _treeclass = null;
public int[] _nodeleft = null;
public int[] _noderight = null;
public int[] _nodefeature = null;
public double[] _nodethreshold = null;
public double[] _nodevalue = null;
public double[] _nodecover = null;
public String[] _cropclasses = null;
public int[] _pow2 = null;
public double[] _shapweight = null;
public boolean _isloaded = false;
public b4a.example.main _main = null;
public String  _class_globals() throws Exception{
 //BA.debugLineNum = 20;BA.debugLine="Sub Class_Globals";
 //BA.debugLineNum = 22;BA.debugLine="Private Const NUM_TREES As Int = 17600";
_num_trees = (int) (17600);
 //BA.debugLineNum = 23;BA.debugLine="Private Const NUM_NODES As Int = 54664";
_num_nodes = (int) (54664);
 //BA.debugLineNum = 24;BA.debugLine="Private Const NUM_FEATURES As Int = 7";
_num_features = (int) (7);
 //BA.debugLineNum = 25;BA.debugLine="Private Const NUM_CLASSES As Int = 22";
_num_classes = (int) (22);
 //BA.debugLineNum = 26;BA.debugLine="Private Const NUM_MASKS As Int = 128";
_num_masks = (int) (128);
 //BA.debugLineNum = 28;BA.debugLine="Private Const BASE_SCORE As Double = -0.000000238";
_base_score = -0.00000023841858;
 //BA.debugLineNum = 30;BA.debugLine="Private TreeStart(NUM_TREES) As Int";
_treestart = new int[_num_trees];
;
 //BA.debugLineNum = 31;BA.debugLine="Private TreeClass(NUM_TREES) As Int";
_treeclass = new int[_num_trees];
;
 //BA.debugLineNum = 33;BA.debugLine="Private NodeLeft(NUM_NODES) As Int";
_nodeleft = new int[_num_nodes];
;
 //BA.debugLineNum = 34;BA.debugLine="Private NodeRight(NUM_NODES) As Int";
_noderight = new int[_num_nodes];
;
 //BA.debugLineNum = 35;BA.debugLine="Private NodeFeature(NUM_NODES) As Int";
_nodefeature = new int[_num_nodes];
;
 //BA.debugLineNum = 37;BA.debugLine="Private NodeThreshold(NUM_NODES) As Double";
_nodethreshold = new double[_num_nodes];
;
 //BA.debugLineNum = 38;BA.debugLine="Private NodeValue(NUM_NODES) As Double";
_nodevalue = new double[_num_nodes];
;
 //BA.debugLineNum = 39;BA.debugLine="Private NodeCover(NUM_NODES) As Double";
_nodecover = new double[_num_nodes];
;
 //BA.debugLineNum = 41;BA.debugLine="Private CropClasses(NUM_CLASSES) As String";
_cropclasses = new String[_num_classes];
java.util.Arrays.fill(_cropclasses,"");
 //BA.debugLineNum = 43;BA.debugLine="Private Pow2(7) As Int";
_pow2 = new int[(int) (7)];
;
 //BA.debugLineNum = 44;BA.debugLine="Private ShapWeight(7) As Double";
_shapweight = new double[(int) (7)];
;
 //BA.debugLineNum = 46;BA.debugLine="Private IsLoaded As Boolean";
_isloaded = false;
 //BA.debugLineNum = 48;BA.debugLine="End Sub";
return "";
}
public int  _countbits(int _mask) throws Exception{
int _c = 0;
int _j = 0;
 //BA.debugLineNum = 324;BA.debugLine="Private Sub CountBits(Mask As Int) As Int";
 //BA.debugLineNum = 326;BA.debugLine="Dim C As Int = 0";
_c = (int) (0);
 //BA.debugLineNum = 328;BA.debugLine="For j = 0 To NUM_FEATURES - 1";
{
final int step2 = 1;
final int limit2 = (int) (_num_features-1);
_j = (int) (0) ;
for (;_j <= limit2 ;_j = _j + step2 ) {
 //BA.debugLineNum = 330;BA.debugLine="If HasFeature(Mask, j) Then";
if (_hasfeature(_mask,_j)) { 
 //BA.debugLineNum = 331;BA.debugLine="C = C + 1";
_c = (int) (_c+1);
 };
 }
};
 //BA.debugLineNum = 336;BA.debugLine="Return C";
if (true) return _c;
 //BA.debugLineNum = 338;BA.debugLine="End Sub";
return 0;
}
public double  _evaltree(int _nodeindex,int _mask,double[] _x) throws Exception{
int _f = 0;
int _l = 0;
int _r = 0;
double _coverl = 0;
double _coverr = 0;
double _totalcover = 0;
double _valuel = 0;
double _valuer = 0;
 //BA.debugLineNum = 241;BA.debugLine="Private Sub EvalTree(NodeIndex As Int, _";
 //BA.debugLineNum = 245;BA.debugLine="If NodeLeft(NodeIndex) = -1 Then";
if (_nodeleft[_nodeindex]==-1) { 
 //BA.debugLineNum = 247;BA.debugLine="Return NodeValue(NodeIndex)";
if (true) return _nodevalue[_nodeindex];
 };
 //BA.debugLineNum = 251;BA.debugLine="Dim F As Int";
_f = 0;
 //BA.debugLineNum = 252;BA.debugLine="F = NodeFeature(NodeIndex)";
_f = _nodefeature[_nodeindex];
 //BA.debugLineNum = 254;BA.debugLine="Dim L As Int";
_l = 0;
 //BA.debugLineNum = 255;BA.debugLine="Dim R As Int";
_r = 0;
 //BA.debugLineNum = 257;BA.debugLine="L = NodeLeft(NodeIndex)";
_l = _nodeleft[_nodeindex];
 //BA.debugLineNum = 258;BA.debugLine="R = NodeRight(NodeIndex)";
_r = _noderight[_nodeindex];
 //BA.debugLineNum = 260;BA.debugLine="If HasFeature(Mask, F) Then";
if (_hasfeature(_mask,_f)) { 
 //BA.debugLineNum = 262;BA.debugLine="If X(F) < NodeThreshold(NodeIndex) Then";
if (_x[_f]<_nodethreshold[_nodeindex]) { 
 //BA.debugLineNum = 264;BA.debugLine="Return EvalTree(L, Mask, X)";
if (true) return _evaltree(_l,_mask,_x);
 }else {
 //BA.debugLineNum = 268;BA.debugLine="Return EvalTree(R, Mask, X)";
if (true) return _evaltree(_r,_mask,_x);
 };
 }else {
 //BA.debugLineNum = 274;BA.debugLine="Dim CoverL As Double";
_coverl = 0;
 //BA.debugLineNum = 275;BA.debugLine="Dim CoverR As Double";
_coverr = 0;
 //BA.debugLineNum = 277;BA.debugLine="CoverL = NodeCover(L)";
_coverl = _nodecover[_l];
 //BA.debugLineNum = 278;BA.debugLine="CoverR = NodeCover(R)";
_coverr = _nodecover[_r];
 //BA.debugLineNum = 280;BA.debugLine="Dim TotalCover As Double";
_totalcover = 0;
 //BA.debugLineNum = 282;BA.debugLine="TotalCover = CoverL + CoverR";
_totalcover = _coverl+_coverr;
 //BA.debugLineNum = 284;BA.debugLine="If TotalCover <= 0 Then";
if (_totalcover<=0) { 
 //BA.debugLineNum = 286;BA.debugLine="Return 0.5 * EvalTree(L, Mask, X) + _";
if (true) return 0.5*_evaltree(_l,_mask,_x)+0.5*_evaltree(_r,_mask,_x);
 };
 //BA.debugLineNum = 291;BA.debugLine="Dim ValueL As Double";
_valuel = 0;
 //BA.debugLineNum = 292;BA.debugLine="Dim ValueR As Double";
_valuer = 0;
 //BA.debugLineNum = 294;BA.debugLine="ValueL = EvalTree(L, Mask, X)";
_valuel = _evaltree(_l,_mask,_x);
 //BA.debugLineNum = 295;BA.debugLine="ValueR = EvalTree(R, Mask, X)";
_valuer = _evaltree(_r,_mask,_x);
 //BA.debugLineNum = 297;BA.debugLine="Return (CoverL * ValueL + _                 Cove";
if (true) return (_coverl*_valuel+_coverr*_valuer)/(double)_totalcover;
 };
 //BA.debugLineNum = 302;BA.debugLine="End Sub";
return 0;
}
public String  _getclassname(int _classindex) throws Exception{
 //BA.debugLineNum = 632;BA.debugLine="Public Sub GetClassName(ClassIndex As Int) As Stri";
 //BA.debugLineNum = 634;BA.debugLine="If ClassIndex < 0 Or ClassIndex >= NUM_CLASSES Th";
if (_classindex<0 || _classindex>=_num_classes) { 
 //BA.debugLineNum = 635;BA.debugLine="Return \"\"";
if (true) return "";
 };
 //BA.debugLineNum = 638;BA.debugLine="Return CropClasses(ClassIndex)";
if (true) return _cropclasses[_classindex];
 //BA.debugLineNum = 640;BA.debugLine="End Sub";
return "";
}
public boolean  _hasfeature(int _mask,int _featureindex) throws Exception{
int _q = 0;
 //BA.debugLineNum = 309;BA.debugLine="Private Sub HasFeature(Mask As Int, FeatureIndex A";
 //BA.debugLineNum = 311;BA.debugLine="Dim Q As Int";
_q = 0;
 //BA.debugLineNum = 313;BA.debugLine="Q = Floor(Mask / Pow2(FeatureIndex))";
_q = (int) (__c.Floor(_mask/(double)_pow2[_featureindex]));
 //BA.debugLineNum = 315;BA.debugLine="Return (Q Mod 2) = 1";
if (true) return (_q%2)==1;
 //BA.debugLineNum = 317;BA.debugLine="End Sub";
return false;
}
public String  _initialize(anywheresoftware.b4a.BA _ba) throws Exception{
innerInitialize(_ba);
 //BA.debugLineNum = 51;BA.debugLine="Public Sub Initialize";
 //BA.debugLineNum = 53;BA.debugLine="IsLoaded = False";
_isloaded = __c.False;
 //BA.debugLineNum = 55;BA.debugLine="CropClasses(0) = \"apple\"";
_cropclasses[(int) (0)] = "apple";
 //BA.debugLineNum = 56;BA.debugLine="CropClasses(1) = \"banana\"";
_cropclasses[(int) (1)] = "banana";
 //BA.debugLineNum = 57;BA.debugLine="CropClasses(2) = \"blackgram\"";
_cropclasses[(int) (2)] = "blackgram";
 //BA.debugLineNum = 58;BA.debugLine="CropClasses(3) = \"chickpea\"";
_cropclasses[(int) (3)] = "chickpea";
 //BA.debugLineNum = 59;BA.debugLine="CropClasses(4) = \"coconut\"";
_cropclasses[(int) (4)] = "coconut";
 //BA.debugLineNum = 60;BA.debugLine="CropClasses(5) = \"coffee\"";
_cropclasses[(int) (5)] = "coffee";
 //BA.debugLineNum = 61;BA.debugLine="CropClasses(6) = \"cotton\"";
_cropclasses[(int) (6)] = "cotton";
 //BA.debugLineNum = 62;BA.debugLine="CropClasses(7) = \"grapes\"";
_cropclasses[(int) (7)] = "grapes";
 //BA.debugLineNum = 63;BA.debugLine="CropClasses(8) = \"jute\"";
_cropclasses[(int) (8)] = "jute";
 //BA.debugLineNum = 64;BA.debugLine="CropClasses(9) = \"kidneybeans\"";
_cropclasses[(int) (9)] = "kidneybeans";
 //BA.debugLineNum = 65;BA.debugLine="CropClasses(10) = \"lentil\"";
_cropclasses[(int) (10)] = "lentil";
 //BA.debugLineNum = 66;BA.debugLine="CropClasses(11) = \"maize\"";
_cropclasses[(int) (11)] = "maize";
 //BA.debugLineNum = 67;BA.debugLine="CropClasses(12) = \"mango\"";
_cropclasses[(int) (12)] = "mango";
 //BA.debugLineNum = 68;BA.debugLine="CropClasses(13) = \"mothbeans\"";
_cropclasses[(int) (13)] = "mothbeans";
 //BA.debugLineNum = 69;BA.debugLine="CropClasses(14) = \"mungbean\"";
_cropclasses[(int) (14)] = "mungbean";
 //BA.debugLineNum = 70;BA.debugLine="CropClasses(15) = \"muskmelon\"";
_cropclasses[(int) (15)] = "muskmelon";
 //BA.debugLineNum = 71;BA.debugLine="CropClasses(16) = \"orange\"";
_cropclasses[(int) (16)] = "orange";
 //BA.debugLineNum = 72;BA.debugLine="CropClasses(17) = \"papaya\"";
_cropclasses[(int) (17)] = "papaya";
 //BA.debugLineNum = 73;BA.debugLine="CropClasses(18) = \"pigeonpeas\"";
_cropclasses[(int) (18)] = "pigeonpeas";
 //BA.debugLineNum = 74;BA.debugLine="CropClasses(19) = \"pomegranate\"";
_cropclasses[(int) (19)] = "pomegranate";
 //BA.debugLineNum = 75;BA.debugLine="CropClasses(20) = \"rice\"";
_cropclasses[(int) (20)] = "rice";
 //BA.debugLineNum = 76;BA.debugLine="CropClasses(21) = \"watermelon\"";
_cropclasses[(int) (21)] = "watermelon";
 //BA.debugLineNum = 78;BA.debugLine="Pow2(0) = 1";
_pow2[(int) (0)] = (int) (1);
 //BA.debugLineNum = 79;BA.debugLine="Pow2(1) = 2";
_pow2[(int) (1)] = (int) (2);
 //BA.debugLineNum = 80;BA.debugLine="Pow2(2) = 4";
_pow2[(int) (2)] = (int) (4);
 //BA.debugLineNum = 81;BA.debugLine="Pow2(3) = 8";
_pow2[(int) (3)] = (int) (8);
 //BA.debugLineNum = 82;BA.debugLine="Pow2(4) = 16";
_pow2[(int) (4)] = (int) (16);
 //BA.debugLineNum = 83;BA.debugLine="Pow2(5) = 32";
_pow2[(int) (5)] = (int) (32);
 //BA.debugLineNum = 84;BA.debugLine="Pow2(6) = 64";
_pow2[(int) (6)] = (int) (64);
 //BA.debugLineNum = 87;BA.debugLine="ShapWeight(0) = 1 / 7";
_shapweight[(int) (0)] = 1/(double)7;
 //BA.debugLineNum = 88;BA.debugLine="ShapWeight(1) = 1 / 42";
_shapweight[(int) (1)] = 1/(double)42;
 //BA.debugLineNum = 89;BA.debugLine="ShapWeight(2) = 1 / 105";
_shapweight[(int) (2)] = 1/(double)105;
 //BA.debugLineNum = 90;BA.debugLine="ShapWeight(3) = 1 / 140";
_shapweight[(int) (3)] = 1/(double)140;
 //BA.debugLineNum = 91;BA.debugLine="ShapWeight(4) = 1 / 105";
_shapweight[(int) (4)] = 1/(double)105;
 //BA.debugLineNum = 92;BA.debugLine="ShapWeight(5) = 1 / 42";
_shapweight[(int) (5)] = 1/(double)42;
 //BA.debugLineNum = 93;BA.debugLine="ShapWeight(6) = 1 / 7";
_shapweight[(int) (6)] = 1/(double)7;
 //BA.debugLineNum = 95;BA.debugLine="End Sub";
return "";
}
public boolean  _loadmodel() throws Exception{
String _jsontext = "";
anywheresoftware.b4a.objects.collections.JSONParser _parser = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _learner = null;
anywheresoftware.b4a.objects.collections.Map _booster = null;
anywheresoftware.b4a.objects.collections.Map _modelmap = null;
anywheresoftware.b4a.objects.collections.List _trees = null;
anywheresoftware.b4a.objects.collections.List _treeinfo = null;
int _globalnode = 0;
int _t = 0;
anywheresoftware.b4a.objects.collections.Map _treemap = null;
anywheresoftware.b4a.objects.collections.List _leftlist = null;
anywheresoftware.b4a.objects.collections.List _rightlist = null;
anywheresoftware.b4a.objects.collections.List _featurelist = null;
anywheresoftware.b4a.objects.collections.List _thresholdlist = null;
anywheresoftware.b4a.objects.collections.List _coverlist = null;
int _localnodes = 0;
int _n = 0;
int _g = 0;
int _l = 0;
int _r = 0;
 //BA.debugLineNum = 102;BA.debugLine="Public Sub LoadModel As Boolean";
 //BA.debugLineNum = 104;BA.debugLine="Try";
try { //BA.debugLineNum = 106;BA.debugLine="Log(\"Loading XGBoost JSON...\")";
__c.LogImpl("41114116","Loading XGBoost JSON...",0);
 //BA.debugLineNum = 108;BA.debugLine="Dim JSONText As String";
_jsontext = "";
 //BA.debugLineNum = 110;BA.debugLine="JSONText = File.ReadString( _             File.D";
_jsontext = __c.File.ReadString(__c.File.getDirAssets(),"Best_XGBoost_Crop_Model.json");
 //BA.debugLineNum = 114;BA.debugLine="Dim Parser As JSONParser";
_parser = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 115;BA.debugLine="Parser.Initialize(JSONText)";
_parser.Initialize(_jsontext);
 //BA.debugLineNum = 117;BA.debugLine="Dim Root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 118;BA.debugLine="Root = Parser.NextObject";
_root = _parser.NextObject();
 //BA.debugLineNum = 120;BA.debugLine="Dim Learner As Map";
_learner = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 121;BA.debugLine="Learner = Root.Get(\"learner\")";
_learner = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("learner"))));
 //BA.debugLineNum = 123;BA.debugLine="Dim Booster As Map";
_booster = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 124;BA.debugLine="Booster = Learner.Get(\"gradient_booster\")";
_booster = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_learner.Get((Object)("gradient_booster"))));
 //BA.debugLineNum = 126;BA.debugLine="Dim ModelMap As Map";
_modelmap = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 127;BA.debugLine="ModelMap = Booster.Get(\"model\")";
_modelmap = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_booster.Get((Object)("model"))));
 //BA.debugLineNum = 129;BA.debugLine="Dim Trees As List";
_trees = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 130;BA.debugLine="Trees = ModelMap.Get(\"trees\")";
_trees = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_modelmap.Get((Object)("trees"))));
 //BA.debugLineNum = 132;BA.debugLine="Dim TreeInfo As List";
_treeinfo = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 133;BA.debugLine="TreeInfo = ModelMap.Get(\"tree_info\")";
_treeinfo = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_modelmap.Get((Object)("tree_info"))));
 //BA.debugLineNum = 135;BA.debugLine="If Trees.Size <> NUM_TREES Then";
if (_trees.getSize()!=_num_trees) { 
 //BA.debugLineNum = 136;BA.debugLine="Log(\"ERROR: Unexpected tree count\")";
__c.LogImpl("41114146","ERROR: Unexpected tree count",0);
 //BA.debugLineNum = 137;BA.debugLine="Return False";
if (true) return __c.False;
 };
 //BA.debugLineNum = 140;BA.debugLine="Dim GlobalNode As Int = 0";
_globalnode = (int) (0);
 //BA.debugLineNum = 142;BA.debugLine="For t = 0 To Trees.Size - 1";
{
final int step24 = 1;
final int limit24 = (int) (_trees.getSize()-1);
_t = (int) (0) ;
for (;_t <= limit24 ;_t = _t + step24 ) {
 //BA.debugLineNum = 144;BA.debugLine="Dim TreeMap As Map";
_treemap = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 145;BA.debugLine="TreeMap = Trees.Get(t)";
_treemap = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_trees.Get(_t)));
 //BA.debugLineNum = 147;BA.debugLine="Dim LeftList As List";
_leftlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 148;BA.debugLine="Dim RightList As List";
_rightlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 149;BA.debugLine="Dim FeatureList As List";
_featurelist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 150;BA.debugLine="Dim ThresholdList As List";
_thresholdlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 151;BA.debugLine="Dim CoverList As List";
_coverlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 153;BA.debugLine="LeftList = TreeMap.Get(\"left_children\")";
_leftlist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_treemap.Get((Object)("left_children"))));
 //BA.debugLineNum = 154;BA.debugLine="RightList = TreeMap.Get(\"right_children\")";
_rightlist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_treemap.Get((Object)("right_children"))));
 //BA.debugLineNum = 155;BA.debugLine="FeatureList = TreeMap.Get(\"split_indices\")";
_featurelist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_treemap.Get((Object)("split_indices"))));
 //BA.debugLineNum = 156;BA.debugLine="ThresholdList = TreeMap.Get(\"split_conditions\")";
_thresholdlist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_treemap.Get((Object)("split_conditions"))));
 //BA.debugLineNum = 157;BA.debugLine="CoverList = TreeMap.Get(\"sum_hessian\")";
_coverlist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_treemap.Get((Object)("sum_hessian"))));
 //BA.debugLineNum = 159;BA.debugLine="Dim LocalNodes As Int = LeftList.Size";
_localnodes = _leftlist.getSize();
 //BA.debugLineNum = 161;BA.debugLine="TreeStart(t) = GlobalNode";
_treestart[_t] = _globalnode;
 //BA.debugLineNum = 163;BA.debugLine="TreeClass(t) = TreeInfo.Get(t)";
_treeclass[_t] = (int)(BA.ObjectToNumber(_treeinfo.Get(_t)));
 //BA.debugLineNum = 165;BA.debugLine="For n = 0 To LocalNodes - 1";
{
final int step40 = 1;
final int limit40 = (int) (_localnodes-1);
_n = (int) (0) ;
for (;_n <= limit40 ;_n = _n + step40 ) {
 //BA.debugLineNum = 167;BA.debugLine="Dim G As Int";
_g = 0;
 //BA.debugLineNum = 168;BA.debugLine="G = GlobalNode + n";
_g = (int) (_globalnode+_n);
 //BA.debugLineNum = 170;BA.debugLine="Dim L As Int";
_l = 0;
 //BA.debugLineNum = 171;BA.debugLine="Dim R As Int";
_r = 0;
 //BA.debugLineNum = 173;BA.debugLine="L = LeftList.Get(n)";
_l = (int)(BA.ObjectToNumber(_leftlist.Get(_n)));
 //BA.debugLineNum = 174;BA.debugLine="R = RightList.Get(n)";
_r = (int)(BA.ObjectToNumber(_rightlist.Get(_n)));
 //BA.debugLineNum = 176;BA.debugLine="If L >= 0 Then";
if (_l>=0) { 
 //BA.debugLineNum = 177;BA.debugLine="NodeLeft(G) = GlobalNode + L";
_nodeleft[_g] = (int) (_globalnode+_l);
 }else {
 //BA.debugLineNum = 179;BA.debugLine="NodeLeft(G) = -1";
_nodeleft[_g] = (int) (-1);
 };
 //BA.debugLineNum = 182;BA.debugLine="If R >= 0 Then";
if (_r>=0) { 
 //BA.debugLineNum = 183;BA.debugLine="NodeRight(G) = GlobalNode + R";
_noderight[_g] = (int) (_globalnode+_r);
 }else {
 //BA.debugLineNum = 185;BA.debugLine="NodeRight(G) = -1";
_noderight[_g] = (int) (-1);
 };
 //BA.debugLineNum = 188;BA.debugLine="NodeFeature(G) = FeatureList.Get(n)";
_nodefeature[_g] = (int)(BA.ObjectToNumber(_featurelist.Get(_n)));
 //BA.debugLineNum = 190;BA.debugLine="NodeThreshold(G) = ThresholdList.Get(n)";
_nodethreshold[_g] = (double)(BA.ObjectToNumber(_thresholdlist.Get(_n)));
 //BA.debugLineNum = 193;BA.debugLine="NodeValue(G) = ThresholdList.Get(n)";
_nodevalue[_g] = (double)(BA.ObjectToNumber(_thresholdlist.Get(_n)));
 //BA.debugLineNum = 195;BA.debugLine="NodeCover(G) = CoverList.Get(n)";
_nodecover[_g] = (double)(BA.ObjectToNumber(_coverlist.Get(_n)));
 }
};
 //BA.debugLineNum = 199;BA.debugLine="GlobalNode = GlobalNode + LocalNodes";
_globalnode = (int) (_globalnode+_localnodes);
 }
};
 //BA.debugLineNum = 203;BA.debugLine="If GlobalNode <> NUM_NODES Then";
if (_globalnode!=_num_nodes) { 
 //BA.debugLineNum = 205;BA.debugLine="Log(\"ERROR: Node count mismatch: \" & GlobalNode";
__c.LogImpl("41114215","ERROR: Node count mismatch: "+BA.NumberToString(_globalnode),0);
 //BA.debugLineNum = 206;BA.debugLine="Return False";
if (true) return __c.False;
 };
 //BA.debugLineNum = 210;BA.debugLine="IsLoaded = True";
_isloaded = __c.True;
 //BA.debugLineNum = 212;BA.debugLine="Log(\"XGBoost model loaded successfully.\")";
__c.LogImpl("41114222","XGBoost model loaded successfully.",0);
 //BA.debugLineNum = 213;BA.debugLine="Log(\"Trees: \" & NUM_TREES)";
__c.LogImpl("41114223","Trees: "+BA.NumberToString(_num_trees),0);
 //BA.debugLineNum = 214;BA.debugLine="Log(\"Nodes: \" & NUM_NODES)";
__c.LogImpl("41114224","Nodes: "+BA.NumberToString(_num_nodes),0);
 //BA.debugLineNum = 216;BA.debugLine="Return True";
if (true) return __c.True;
 } 
       catch (Exception e74) {
			ba.setLastException(e74); //BA.debugLineNum = 220;BA.debugLine="Log(\"LoadModel error: \" & LastException.Message)";
__c.LogImpl("41114230","LoadModel error: "+__c.LastException(getActivityBA()).getMessage(),0);
 //BA.debugLineNum = 221;BA.debugLine="IsLoaded = False";
_isloaded = __c.False;
 //BA.debugLineNum = 222;BA.debugLine="Return False";
if (true) return __c.False;
 };
 //BA.debugLineNum = 226;BA.debugLine="End Sub";
return false;
}
public String  _predictandexplain(double _n,double _p,double _k,double _temperature,double _humidity,double _ph,double _rainfall) throws Exception{
double[] _x = null;
int _fullmask = 0;
double[] _rawoutput = null;
int _c = 0;
int _t = 0;
int _predictedindex = 0;
double _maxraw = 0;
double[] _probabilities = null;
double _sumexp = 0;
double[] _coalition = null;
int _mask = 0;
double _v = 0;
double[] _shap = null;
int _j = 0;
double _phi = 0;
int _s = 0;
int _newmask = 0;
double _marginal = 0;
double _basevalue = 0;
double _finaloutput = 0;
double _shapsum = 0;
double _reconstructed = 0;
double _residual = 0;
String[] _featurenames = null;
double[] _featurevalues = null;
anywheresoftware.b4a.keywords.StringBuilderWrapper _sb = null;
 //BA.debugLineNum = 356;BA.debugLine="Public Sub PredictAndExplain( _     N As Double, _";
 //BA.debugLineNum = 365;BA.debugLine="If IsLoaded = False Then";
if (_isloaded==__c.False) { 
 //BA.debugLineNum = 367;BA.debugLine="Return \"ERROR: Model is not loaded.\"";
if (true) return "ERROR: Model is not loaded.";
 };
 //BA.debugLineNum = 371;BA.debugLine="Try";
try { //BA.debugLineNum = 373;BA.debugLine="Dim X(NUM_FEATURES) As Double";
_x = new double[_num_features];
;
 //BA.debugLineNum = 375;BA.debugLine="X(0) = N";
_x[(int) (0)] = _n;
 //BA.debugLineNum = 376;BA.debugLine="X(1) = P";
_x[(int) (1)] = _p;
 //BA.debugLineNum = 377;BA.debugLine="X(2) = K";
_x[(int) (2)] = _k;
 //BA.debugLineNum = 378;BA.debugLine="X(3) = Temperature";
_x[(int) (3)] = _temperature;
 //BA.debugLineNum = 379;BA.debugLine="X(4) = Humidity";
_x[(int) (4)] = _humidity;
 //BA.debugLineNum = 380;BA.debugLine="X(5) = PH";
_x[(int) (5)] = _ph;
 //BA.debugLineNum = 381;BA.debugLine="X(6) = Rainfall";
_x[(int) (6)] = _rainfall;
 //BA.debugLineNum = 383;BA.debugLine="Dim FullMask As Int";
_fullmask = 0;
 //BA.debugLineNum = 384;BA.debugLine="FullMask = 127";
_fullmask = (int) (127);
 //BA.debugLineNum = 390;BA.debugLine="Dim RawOutput(NUM_CLASSES) As Double";
_rawoutput = new double[_num_classes];
;
 //BA.debugLineNum = 392;BA.debugLine="For c = 0 To NUM_CLASSES - 1";
{
final int step16 = 1;
final int limit16 = (int) (_num_classes-1);
_c = (int) (0) ;
for (;_c <= limit16 ;_c = _c + step16 ) {
 //BA.debugLineNum = 394;BA.debugLine="RawOutput(c) = BASE_SCORE";
_rawoutput[_c] = _base_score;
 }
};
 //BA.debugLineNum = 398;BA.debugLine="For t = 0 To NUM_TREES - 1";
{
final int step19 = 1;
final int limit19 = (int) (_num_trees-1);
_t = (int) (0) ;
for (;_t <= limit19 ;_t = _t + step19 ) {
 //BA.debugLineNum = 400;BA.debugLine="Dim c As Int";
_c = 0;
 //BA.debugLineNum = 401;BA.debugLine="c = TreeClass(t)";
_c = _treeclass[_t];
 //BA.debugLineNum = 403;BA.debugLine="RawOutput(c) = RawOutput(c) + _";
_rawoutput[_c] = _rawoutput[_c]+_evaltree(_treestart[_t],_fullmask,_x);
 }
};
 //BA.debugLineNum = 412;BA.debugLine="Dim PredictedIndex As Int = 0";
_predictedindex = (int) (0);
 //BA.debugLineNum = 414;BA.debugLine="For c = 1 To NUM_CLASSES - 1";
{
final int step25 = 1;
final int limit25 = (int) (_num_classes-1);
_c = (int) (1) ;
for (;_c <= limit25 ;_c = _c + step25 ) {
 //BA.debugLineNum = 416;BA.debugLine="If RawOutput(c) > RawOutput(PredictedIndex) The";
if (_rawoutput[_c]>_rawoutput[_predictedindex]) { 
 //BA.debugLineNum = 417;BA.debugLine="PredictedIndex = c";
_predictedindex = _c;
 };
 }
};
 //BA.debugLineNum = 426;BA.debugLine="Dim MaxRaw As Double";
_maxraw = 0;
 //BA.debugLineNum = 427;BA.debugLine="MaxRaw = RawOutput(PredictedIndex)";
_maxraw = _rawoutput[_predictedindex];
 //BA.debugLineNum = 429;BA.debugLine="Dim Probabilities(NUM_CLASSES) As Double";
_probabilities = new double[_num_classes];
;
 //BA.debugLineNum = 431;BA.debugLine="Dim SumExp As Double = 0";
_sumexp = 0;
 //BA.debugLineNum = 433;BA.debugLine="For c = 0 To NUM_CLASSES - 1";
{
final int step34 = 1;
final int limit34 = (int) (_num_classes-1);
_c = (int) (0) ;
for (;_c <= limit34 ;_c = _c + step34 ) {
 //BA.debugLineNum = 435;BA.debugLine="Probabilities(c) = Power( _                 2.7";
_probabilities[_c] = __c.Power(2.718281828459045,_rawoutput[_c]-_maxraw);
 //BA.debugLineNum = 439;BA.debugLine="SumExp = SumExp + Probabilities(c)";
_sumexp = _sumexp+_probabilities[_c];
 }
};
 //BA.debugLineNum = 443;BA.debugLine="For c = 0 To NUM_CLASSES - 1";
{
final int step38 = 1;
final int limit38 = (int) (_num_classes-1);
_c = (int) (0) ;
for (;_c <= limit38 ;_c = _c + step38 ) {
 //BA.debugLineNum = 445;BA.debugLine="Probabilities(c) = _                 Probabilit";
_probabilities[_c] = _probabilities[_c]/(double)_sumexp;
 }
};
 //BA.debugLineNum = 456;BA.debugLine="Dim Coalition(NUM_MASKS) As Double";
_coalition = new double[_num_masks];
;
 //BA.debugLineNum = 458;BA.debugLine="For Mask = 0 To NUM_MASKS - 1";
{
final int step42 = 1;
final int limit42 = (int) (_num_masks-1);
_mask = (int) (0) ;
for (;_mask <= limit42 ;_mask = _mask + step42 ) {
 //BA.debugLineNum = 460;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 461;BA.debugLine="V = BASE_SCORE";
_v = _base_score;
 //BA.debugLineNum = 463;BA.debugLine="For t = 0 To NUM_TREES - 1";
{
final int step45 = 1;
final int limit45 = (int) (_num_trees-1);
_t = (int) (0) ;
for (;_t <= limit45 ;_t = _t + step45 ) {
 //BA.debugLineNum = 465;BA.debugLine="If TreeClass(t) = PredictedIndex Then";
if (_treeclass[_t]==_predictedindex) { 
 //BA.debugLineNum = 467;BA.debugLine="V = V + EvalTree( _                         T";
_v = _v+_evaltree(_treestart[_t],_mask,_x);
 };
 }
};
 //BA.debugLineNum = 476;BA.debugLine="Coalition(Mask) = V";
_coalition[_mask] = _v;
 }
};
 //BA.debugLineNum = 484;BA.debugLine="Dim SHAP(NUM_FEATURES) As Double";
_shap = new double[_num_features];
;
 //BA.debugLineNum = 486;BA.debugLine="For j = 0 To NUM_FEATURES - 1";
{
final int step53 = 1;
final int limit53 = (int) (_num_features-1);
_j = (int) (0) ;
for (;_j <= limit53 ;_j = _j + step53 ) {
 //BA.debugLineNum = 488;BA.debugLine="Dim Phi As Double = 0";
_phi = 0;
 //BA.debugLineNum = 490;BA.debugLine="For Mask = 0 To NUM_MASKS - 1";
{
final int step55 = 1;
final int limit55 = (int) (_num_masks-1);
_mask = (int) (0) ;
for (;_mask <= limit55 ;_mask = _mask + step55 ) {
 //BA.debugLineNum = 492;BA.debugLine="If HasFeature(Mask, j) = False Then";
if (_hasfeature(_mask,_j)==__c.False) { 
 //BA.debugLineNum = 494;BA.debugLine="Dim S As Int";
_s = 0;
 //BA.debugLineNum = 495;BA.debugLine="S = CountBits(Mask)";
_s = _countbits(_mask);
 //BA.debugLineNum = 497;BA.debugLine="Dim NewMask As Int";
_newmask = 0;
 //BA.debugLineNum = 498;BA.debugLine="NewMask = Mask + Pow2(j)";
_newmask = (int) (_mask+_pow2[_j]);
 //BA.debugLineNum = 500;BA.debugLine="Dim Marginal As Double";
_marginal = 0;
 //BA.debugLineNum = 502;BA.debugLine="Marginal = Coalition(NewMask) - _";
_marginal = _coalition[_newmask]-_coalition[_mask];
 //BA.debugLineNum = 505;BA.debugLine="Phi = Phi + _                         ShapWei";
_phi = _phi+_shapweight[_s]*_marginal;
 };
 }
};
 //BA.debugLineNum = 512;BA.debugLine="SHAP(j) = Phi";
_shap[_j] = _phi;
 }
};
 //BA.debugLineNum = 520;BA.debugLine="Dim BaseValue As Double";
_basevalue = 0;
 //BA.debugLineNum = 521;BA.debugLine="BaseValue = Coalition(0)";
_basevalue = _coalition[(int) (0)];
 //BA.debugLineNum = 523;BA.debugLine="Dim FinalOutput As Double";
_finaloutput = 0;
 //BA.debugLineNum = 524;BA.debugLine="FinalOutput = Coalition(127)";
_finaloutput = _coalition[(int) (127)];
 //BA.debugLineNum = 526;BA.debugLine="Dim ShapSum As Double";
_shapsum = 0;
 //BA.debugLineNum = 527;BA.debugLine="ShapSum = 0";
_shapsum = 0;
 //BA.debugLineNum = 529;BA.debugLine="For j = 0 To NUM_FEATURES - 1";
{
final int step74 = 1;
final int limit74 = (int) (_num_features-1);
_j = (int) (0) ;
for (;_j <= limit74 ;_j = _j + step74 ) {
 //BA.debugLineNum = 531;BA.debugLine="ShapSum = ShapSum + SHAP(j)";
_shapsum = _shapsum+_shap[_j];
 }
};
 //BA.debugLineNum = 535;BA.debugLine="Dim Reconstructed As Double";
_reconstructed = 0;
 //BA.debugLineNum = 536;BA.debugLine="Reconstructed = BaseValue + ShapSum";
_reconstructed = _basevalue+_shapsum;
 //BA.debugLineNum = 538;BA.debugLine="Dim Residual As Double";
_residual = 0;
 //BA.debugLineNum = 539;BA.debugLine="Residual = FinalOutput - Reconstructed";
_residual = _finaloutput-_reconstructed;
 //BA.debugLineNum = 545;BA.debugLine="Dim FeatureNames() As String = Array As String(";
_featurenames = new String[]{"N","P","K","Temperature","Humidity","pH","Rainfall"};
 //BA.debugLineNum = 554;BA.debugLine="Dim FeatureValues(7) As Double";
_featurevalues = new double[(int) (7)];
;
 //BA.debugLineNum = 556;BA.debugLine="FeatureValues(0) = N";
_featurevalues[(int) (0)] = _n;
 //BA.debugLineNum = 557;BA.debugLine="FeatureValues(1) = P";
_featurevalues[(int) (1)] = _p;
 //BA.debugLineNum = 558;BA.debugLine="FeatureValues(2) = K";
_featurevalues[(int) (2)] = _k;
 //BA.debugLineNum = 559;BA.debugLine="FeatureValues(3) = Temperature";
_featurevalues[(int) (3)] = _temperature;
 //BA.debugLineNum = 560;BA.debugLine="FeatureValues(4) = Humidity";
_featurevalues[(int) (4)] = _humidity;
 //BA.debugLineNum = 561;BA.debugLine="FeatureValues(5) = PH";
_featurevalues[(int) (5)] = _ph;
 //BA.debugLineNum = 562;BA.debugLine="FeatureValues(6) = Rainfall";
_featurevalues[(int) (6)] = _rainfall;
 //BA.debugLineNum = 564;BA.debugLine="Dim SB As StringBuilder";
_sb = new anywheresoftware.b4a.keywords.StringBuilderWrapper();
 //BA.debugLineNum = 565;BA.debugLine="SB.Initialize";
_sb.Initialize();
 //BA.debugLineNum = 567;BA.debugLine="SB.Append(\"PREDICTED CROP: \")";
_sb.Append("PREDICTED CROP: ");
 //BA.debugLineNum = 568;BA.debugLine="SB.Append(CropClasses(PredictedIndex))";
_sb.Append(_cropclasses[_predictedindex]);
 //BA.debugLineNum = 569;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 571;BA.debugLine="SB.Append(\"CLASS INDEX: \")";
_sb.Append("CLASS INDEX: ");
 //BA.debugLineNum = 572;BA.debugLine="SB.Append(PredictedIndex)";
_sb.Append(BA.NumberToString(_predictedindex));
 //BA.debugLineNum = 573;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 575;BA.debugLine="SB.Append(\"PROBABILITY: \")";
_sb.Append("PROBABILITY: ");
 //BA.debugLineNum = 576;BA.debugLine="SB.Append(NumberFormat2( _             Probabili";
_sb.Append(__c.NumberFormat2(_probabilities[_predictedindex]*100,(int) (1),(int) (6),(int) (6),__c.False));
 //BA.debugLineNum = 579;BA.debugLine="SB.Append(\" %\")";
_sb.Append(" %");
 //BA.debugLineNum = 580;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 582;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 583;BA.debugLine="SB.Append(\"BASE VALUE: \")";
_sb.Append("BASE VALUE: ");
 //BA.debugLineNum = 584;BA.debugLine="SB.Append(NumberFormat2(BaseValue, 1, 8, 8, Fals";
_sb.Append(__c.NumberFormat2(_basevalue,(int) (1),(int) (8),(int) (8),__c.False));
 //BA.debugLineNum = 585;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 587;BA.debugLine="SB.Append(\"FINAL RAW OUTPUT: \")";
_sb.Append("FINAL RAW OUTPUT: ");
 //BA.debugLineNum = 588;BA.debugLine="SB.Append(NumberFormat2(FinalOutput, 1, 8, 8, Fa";
_sb.Append(__c.NumberFormat2(_finaloutput,(int) (1),(int) (8),(int) (8),__c.False));
 //BA.debugLineNum = 589;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 591;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 592;BA.debugLine="SB.Append(\"LOCAL SHAP VALUES\")";
_sb.Append("LOCAL SHAP VALUES");
 //BA.debugLineNum = 593;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 595;BA.debugLine="For j = 0 To NUM_FEATURES - 1";
{
final int step112 = 1;
final int limit112 = (int) (_num_features-1);
_j = (int) (0) ;
for (;_j <= limit112 ;_j = _j + step112 ) {
 //BA.debugLineNum = 597;BA.debugLine="SB.Append(FeatureNames(j))";
_sb.Append(_featurenames[_j]);
 //BA.debugLineNum = 598;BA.debugLine="SB.Append(\" = \")";
_sb.Append(" = ");
 //BA.debugLineNum = 599;BA.debugLine="SB.Append(NumberFormat2( _                 Feat";
_sb.Append(__c.NumberFormat2(_featurevalues[_j],(int) (1),(int) (6),(int) (6),__c.False));
 //BA.debugLineNum = 602;BA.debugLine="SB.Append(\"  |  SHAP = \")";
_sb.Append("  |  SHAP = ");
 //BA.debugLineNum = 604;BA.debugLine="SB.Append(NumberFormat2( _                 SHAP";
_sb.Append(__c.NumberFormat2(_shap[_j],(int) (1),(int) (8),(int) (8),__c.False));
 //BA.debugLineNum = 607;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 }
};
 //BA.debugLineNum = 611;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 612;BA.debugLine="SB.Append(\"BASE + SUM(SHAP): \")";
_sb.Append("BASE + SUM(SHAP): ");
 //BA.debugLineNum = 613;BA.debugLine="SB.Append(NumberFormat2( _             Reconstru";
_sb.Append(__c.NumberFormat2(_reconstructed,(int) (1),(int) (8),(int) (8),__c.False));
 //BA.debugLineNum = 616;BA.debugLine="SB.Append(CRLF)";
_sb.Append(__c.CRLF);
 //BA.debugLineNum = 617;BA.debugLine="SB.Append(\"ADDITIVITY RESIDUAL: \")";
_sb.Append("ADDITIVITY RESIDUAL: ");
 //BA.debugLineNum = 618;BA.debugLine="SB.Append(NumberFormat2( _             Residual,";
_sb.Append(__c.NumberFormat2(_residual,(int) (1),(int) (10),(int) (10),__c.False));
 //BA.debugLineNum = 621;BA.debugLine="Return SB.ToString";
if (true) return _sb.ToString();
 } 
       catch (Exception e128) {
			ba.setLastException(e128); //BA.debugLineNum = 625;BA.debugLine="Return \"Prediction error: \" & LastException.Mess";
if (true) return "Prediction error: "+__c.LastException(getActivityBA()).getMessage();
 };
 //BA.debugLineNum = 629;BA.debugLine="End Sub";
return "";
}
public Object callSub(String sub, Object sender, Object[] args) throws Exception {
BA.senderHolder.set(sender);
return BA.SubDelegator.SubNotFound;
}
}

B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Class
Version=13.3
@EndOfDesignText@

'============================================================
' XGBoostSHAPModel.bas
'
' Multiclass XGBoost + Exact Coalition SHAP
' Crop Recommendation - 22 classes
'
' Model: Best_XGBoost_Crop_Model.json
' Features: 7
' Trees: 17600
' Classes: 22
'
' SHAP:
' Tree-path-dependent coalition expectations
' Raw output / margin
'
' B4A 13.30
'============================================================

Sub Class_Globals

	Private Const NUM_TREES As Int = 17600
	Private Const NUM_NODES As Int = 54664
	Private Const NUM_FEATURES As Int = 7
	Private Const NUM_CLASSES As Int = 22
	Private Const NUM_MASKS As Int = 128

	Private Const BASE_SCORE As Double = -0.00000023841858

	Private TreeStart(NUM_TREES) As Int
	Private TreeClass(NUM_TREES) As Int

	Private NodeLeft(NUM_NODES) As Int
	Private NodeRight(NUM_NODES) As Int
	Private NodeFeature(NUM_NODES) As Int

	Private NodeThreshold(NUM_NODES) As Double
	Private NodeValue(NUM_NODES) As Double
	Private NodeCover(NUM_NODES) As Double

	Private CropClasses(NUM_CLASSES) As String

	Private Pow2(7) As Int
	Private ShapWeight(7) As Double

	Private IsLoaded As Boolean

End Sub


Public Sub Initialize

	IsLoaded = False

	CropClasses(0) = "apple"
	CropClasses(1) = "banana"
	CropClasses(2) = "blackgram"
	CropClasses(3) = "chickpea"
	CropClasses(4) = "coconut"
	CropClasses(5) = "coffee"
	CropClasses(6) = "cotton"
	CropClasses(7) = "grapes"
	CropClasses(8) = "jute"
	CropClasses(9) = "kidneybeans"
	CropClasses(10) = "lentil"
	CropClasses(11) = "maize"
	CropClasses(12) = "mango"
	CropClasses(13) = "mothbeans"
	CropClasses(14) = "mungbean"
	CropClasses(15) = "muskmelon"
	CropClasses(16) = "orange"
	CropClasses(17) = "papaya"
	CropClasses(18) = "pigeonpeas"
	CropClasses(19) = "pomegranate"
	CropClasses(20) = "rice"
	CropClasses(21) = "watermelon"

	Pow2(0) = 1
	Pow2(1) = 2
	Pow2(2) = 4
	Pow2(3) = 8
	Pow2(4) = 16
	Pow2(5) = 32
	Pow2(6) = 64

	' Shapley coefficients for M = 7
	ShapWeight(0) = 1 / 7
	ShapWeight(1) = 1 / 42
	ShapWeight(2) = 1 / 105
	ShapWeight(3) = 1 / 140
	ShapWeight(4) = 1 / 105
	ShapWeight(5) = 1 / 42
	ShapWeight(6) = 1 / 7

End Sub


'============================================================
' LOAD MODEL JSON
'============================================================

Public Sub LoadModel As Boolean

	Try

		Log("Loading XGBoost JSON...")

		Dim JSONText As String

		JSONText = File.ReadString( _
            File.DirAssets, _
            "Best_XGBoost_Crop_Model.json")

		Dim Parser As JSONParser
		Parser.Initialize(JSONText)

		Dim Root As Map
		Root = Parser.NextObject

		Dim Learner As Map
		Learner = Root.Get("learner")

		Dim Booster As Map
		Booster = Learner.Get("gradient_booster")

		Dim ModelMap As Map
		ModelMap = Booster.Get("model")

		Dim Trees As List
		Trees = ModelMap.Get("trees")

		Dim TreeInfo As List
		TreeInfo = ModelMap.Get("tree_info")

		If Trees.Size <> NUM_TREES Then
			Log("ERROR: Unexpected tree count")
			Return False
		End If

		Dim GlobalNode As Int = 0

		For t = 0 To Trees.Size - 1

			Dim TreeMap As Map
			TreeMap = Trees.Get(t)

			Dim LeftList As List
			Dim RightList As List
			Dim FeatureList As List
			Dim ThresholdList As List
			Dim CoverList As List

			LeftList = TreeMap.Get("left_children")
			RightList = TreeMap.Get("right_children")
			FeatureList = TreeMap.Get("split_indices")
			ThresholdList = TreeMap.Get("split_conditions")
			CoverList = TreeMap.Get("sum_hessian")

			Dim LocalNodes As Int = LeftList.Size

			TreeStart(t) = GlobalNode

			TreeClass(t) = TreeInfo.Get(t)

			For n = 0 To LocalNodes - 1

				Dim G As Int
				G = GlobalNode + n

				Dim L As Int
				Dim R As Int

				L = LeftList.Get(n)
				R = RightList.Get(n)

				If L >= 0 Then
					NodeLeft(G) = GlobalNode + L
				Else
					NodeLeft(G) = -1
				End If

				If R >= 0 Then
					NodeRight(G) = GlobalNode + R
				Else
					NodeRight(G) = -1
				End If

				NodeFeature(G) = FeatureList.Get(n)

				NodeThreshold(G) = ThresholdList.Get(n)

				' For leaves, split_conditions stores leaf output.
				NodeValue(G) = ThresholdList.Get(n)

				NodeCover(G) = CoverList.Get(n)

			Next

			GlobalNode = GlobalNode + LocalNodes

		Next

		If GlobalNode <> NUM_NODES Then

			Log("ERROR: Node count mismatch: " & GlobalNode)
			Return False

		End If

		IsLoaded = True

		Log("XGBoost model loaded successfully.")
		Log("Trees: " & NUM_TREES)
		Log("Nodes: " & NUM_NODES)

		Return True

	Catch

		Log("LoadModel error: " & LastException.Message)
		IsLoaded = False
		Return False

	End Try

End Sub


'============================================================
' TREE EVALUATION WITH MISSING FEATURES
'
' If feature is present:
'     Follow the corresponding branch.
'
' If feature is absent:
'     Calculate cover-weighted expectation.
'
' This defines v_x(S) for coalition S.
'============================================================

Private Sub EvalTree(NodeIndex As Int, _
                     Mask As Int, _
                     X() As Double) As Double

	If NodeLeft(NodeIndex) = -1 Then

		Return NodeValue(NodeIndex)

	End If

	Dim F As Int
	F = NodeFeature(NodeIndex)

	Dim L As Int
	Dim R As Int

	L = NodeLeft(NodeIndex)
	R = NodeRight(NodeIndex)

	If HasFeature(Mask, F) Then

		If X(F) < NodeThreshold(NodeIndex) Then

			Return EvalTree(L, Mask, X)

		Else

			Return EvalTree(R, Mask, X)

		End If

	Else

		Dim CoverL As Double
		Dim CoverR As Double

		CoverL = NodeCover(L)
		CoverR = NodeCover(R)

		Dim TotalCover As Double

		TotalCover = CoverL + CoverR

		If TotalCover <= 0 Then

			Return 0.5 * EvalTree(L, Mask, X) + _
                   0.5 * EvalTree(R, Mask, X)

		End If

		Dim ValueL As Double
		Dim ValueR As Double

		ValueL = EvalTree(L, Mask, X)
		ValueR = EvalTree(R, Mask, X)

		Return (CoverL * ValueL + _
                CoverR * ValueR) / TotalCover

	End If

End Sub


'============================================================
' CHECK WHETHER FEATURE IS INCLUDED IN COALITION
'============================================================

Private Sub HasFeature(Mask As Int, FeatureIndex As Int) As Boolean

	Dim Q As Int

	Q = Floor(Mask / Pow2(FeatureIndex))

	Return (Q Mod 2) = 1

End Sub


'============================================================
' COUNT NUMBER OF FEATURES IN COALITION
'============================================================

Private Sub CountBits(Mask As Int) As Int

	Dim C As Int = 0

	For j = 0 To NUM_FEATURES - 1

		If HasFeature(Mask, j) Then
			C = C + 1
		End If

	Next

	Return C

End Sub


'============================================================
' PREDICT AND EXPLAIN ONE SAMPLE
'
' Input order:
' N, P, K, Temperature, Humidity, pH, Rainfall
'
' Output:
' Predicted class
' Probability
' Base value
' Seven SHAP values
' Raw model output
' Additivity check
'============================================================

Public Sub PredictAndExplain( _
    N As Double, _
    P As Double, _
    K As Double, _
    Temperature As Double, _
    Humidity As Double, _
    PH As Double, _
    Rainfall As Double) As String

	If IsLoaded = False Then

		Return "ERROR: Model is not loaded."

	End If

	Try

		Dim X(NUM_FEATURES) As Double

		X(0) = N
		X(1) = P
		X(2) = K
		X(3) = Temperature
		X(4) = Humidity
		X(5) = PH
		X(6) = Rainfall

		Dim FullMask As Int
		FullMask = 127

		'----------------------------------------------------
		' 1. Calculate raw outputs for all 22 classes
		'----------------------------------------------------

		Dim RawOutput(NUM_CLASSES) As Double

		For c = 0 To NUM_CLASSES - 1

			RawOutput(c) = BASE_SCORE

		Next

		For t = 0 To NUM_TREES - 1

			Dim c As Int
			c = TreeClass(t)

			RawOutput(c) = RawOutput(c) + _
                EvalTree(TreeStart(t), FullMask, X)

		Next

		'----------------------------------------------------
		' 2. Find predicted class
		'----------------------------------------------------

		Dim PredictedIndex As Int = 0

		For c = 1 To NUM_CLASSES - 1

			If RawOutput(c) > RawOutput(PredictedIndex) Then
				PredictedIndex = c
			End If

		Next

		'----------------------------------------------------
		' 3. Calculate softmax probabilities
		'----------------------------------------------------

		Dim MaxRaw As Double
		MaxRaw = RawOutput(PredictedIndex)

		Dim Probabilities(NUM_CLASSES) As Double

		Dim SumExp As Double = 0

		For c = 0 To NUM_CLASSES - 1

			Probabilities(c) = Power( _
                2.718281828459045, _
                RawOutput(c) - MaxRaw)

			SumExp = SumExp + Probabilities(c)

		Next

		For c = 0 To NUM_CLASSES - 1

			Probabilities(c) = _
                Probabilities(c) / SumExp

		Next

		'----------------------------------------------------
		' 4. Calculate all coalition values for predicted class
		'
		' 128 possible subsets for 7 features.
		'----------------------------------------------------

		Dim Coalition(NUM_MASKS) As Double

		For Mask = 0 To NUM_MASKS - 1

			Dim V As Double
			V = BASE_SCORE

			For t = 0 To NUM_TREES - 1

				If TreeClass(t) = PredictedIndex Then

					V = V + EvalTree( _
                        TreeStart(t), _
                        Mask, _
                        X)

				End If

			Next

			Coalition(Mask) = V

		Next

		'----------------------------------------------------
		' 5. Calculate exact Shapley values
		'----------------------------------------------------

		Dim SHAP(NUM_FEATURES) As Double

		For j = 0 To NUM_FEATURES - 1

			Dim Phi As Double = 0

			For Mask = 0 To NUM_MASKS - 1

				If HasFeature(Mask, j) = False Then

					Dim S As Int
					S = CountBits(Mask)

					Dim NewMask As Int
					NewMask = Mask + Pow2(j)

					Dim Marginal As Double

					Marginal = Coalition(NewMask) - _
                               Coalition(Mask)

					Phi = Phi + _
                        ShapWeight(S) * Marginal

				End If

			Next

			SHAP(j) = Phi

		Next

		'----------------------------------------------------
		' 6. Base value and final output
		'----------------------------------------------------

		Dim BaseValue As Double
		BaseValue = Coalition(0)

		Dim FinalOutput As Double
		FinalOutput = Coalition(127)

		Dim ShapSum As Double
		ShapSum = 0

		For j = 0 To NUM_FEATURES - 1

			ShapSum = ShapSum + SHAP(j)

		Next

		Dim Reconstructed As Double
		Reconstructed = BaseValue + ShapSum

		Dim Residual As Double
		Residual = FinalOutput - Reconstructed

		'----------------------------------------------------
		' 7. Prepare result
		'----------------------------------------------------

		Dim FeatureNames() As String = Array As String( _
            "N", _
            "P", _
            "K", _
            "Temperature", _
            "Humidity", _
            "pH", _
            "Rainfall")

		Dim FeatureValues(7) As Double

		FeatureValues(0) = N
		FeatureValues(1) = P
		FeatureValues(2) = K
		FeatureValues(3) = Temperature
		FeatureValues(4) = Humidity
		FeatureValues(5) = PH
		FeatureValues(6) = Rainfall

		Dim SB As StringBuilder
		SB.Initialize

		SB.Append("PREDICTED CROP: ")
		SB.Append(CropClasses(PredictedIndex))
		SB.Append(CRLF)

		SB.Append("CLASS INDEX: ")
		SB.Append(PredictedIndex)
		SB.Append(CRLF)

		SB.Append("PROBABILITY: ")
		SB.Append(NumberFormat2( _
            Probabilities(PredictedIndex) * 100, _
            1, 6, 6, False))
		SB.Append(" %")
		SB.Append(CRLF)

		SB.Append(CRLF)
		SB.Append("BASE VALUE: ")
		SB.Append(NumberFormat2(BaseValue, 1, 8, 8, False))
		SB.Append(CRLF)

		SB.Append("FINAL RAW OUTPUT: ")
		SB.Append(NumberFormat2(FinalOutput, 1, 8, 8, False))
		SB.Append(CRLF)

		SB.Append(CRLF)
		SB.Append("LOCAL SHAP VALUES")
		SB.Append(CRLF)

		For j = 0 To NUM_FEATURES - 1

			SB.Append(FeatureNames(j))
			SB.Append(" = ")
			SB.Append(NumberFormat2( _
                FeatureValues(j), 1, 6, 6, False))

			SB.Append("  |  SHAP = ")

			SB.Append(NumberFormat2( _
                SHAP(j), 1, 8, 8, False))

			SB.Append(CRLF)

		Next

		SB.Append(CRLF)
		SB.Append("BASE + SUM(SHAP): ")
		SB.Append(NumberFormat2( _
            Reconstructed, 1, 8, 8, False))

		SB.Append(CRLF)
		SB.Append("ADDITIVITY RESIDUAL: ")
		SB.Append(NumberFormat2( _
            Residual, 1, 10, 10, False))

		Return SB.ToString

	Catch

		Return "Prediction error: " & LastException.Message

	End Try

End Sub


Public Sub GetClassName(ClassIndex As Int) As String

	If ClassIndex < 0 Or ClassIndex >= NUM_CLASSES Then
		Return ""
	End If

	Return CropClasses(ClassIndex)

End Sub


